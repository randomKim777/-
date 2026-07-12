package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BoardRepository
import com.example.data.Comment
import com.example.data.Post
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BoardViewModel(
    application: Application,
    private val repository: BoardRepository
) : AndroidViewModel(application) {

    private val _selectedCategory = MutableStateFlow("전체")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Dynamically combined flow that reactive-queries database based on category and search query
    val posts: StateFlow<List<Post>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        category to query
    }.flatMapLatest { (category, query) ->
        if (query.isBlank()) {
            repository.getPostsByCategory(category)
        } else {
            repository.searchPosts(query, category)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getPostById(postId: Int): StateFlow<Post?> {
        return repository.getPostById(postId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun getCommentsForPost(postId: Int): StateFlow<List<Comment>> {
        return repository.getCommentsForPost(postId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun createPost(title: String, content: String, category: String, writer: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val normalizedWriter = writer.trim().ifBlank { "익명" }
            val normalizedTitle = title.trim()
            val normalizedContent = content.trim()
            if (normalizedTitle.isNotEmpty() && normalizedContent.isNotEmpty()) {
                repository.insertPost(
                    Post(
                        title = normalizedTitle,
                        content = normalizedContent,
                        category = category,
                        writer = normalizedWriter
                    )
                )
                onComplete()
            }
        }
    }

    fun updatePost(postId: Int, title: String, content: String, category: String, writer: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val normalizedWriter = writer.trim().ifBlank { "익명" }
            val normalizedTitle = title.trim()
            val normalizedContent = content.trim()
            if (normalizedTitle.isNotEmpty() && normalizedContent.isNotEmpty()) {
                // Fetch existing post to preserve likes/views/etc
                viewModelScope.launch {
                    val currentPost = repository.getPostById(postId).stateIn(viewModelScope).value
                    if (currentPost != null) {
                        repository.updatePost(
                            currentPost.copy(
                                title = normalizedTitle,
                                content = normalizedContent,
                                category = category,
                                writer = normalizedWriter
                            )
                        )
                    } else {
                        repository.updatePost(
                            Post(
                                id = postId,
                                title = normalizedTitle,
                                content = normalizedContent,
                                category = category,
                                writer = normalizedWriter
                            )
                        )
                    }
                    onComplete()
                }
            }
        }
    }

    fun deletePost(post: Post, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deletePost(post)
            onComplete()
        }
    }

    fun incrementLikes(postId: Int) {
        viewModelScope.launch {
            repository.incrementLikes(postId)
        }
    }

    fun incrementViews(postId: Int) {
        viewModelScope.launch {
            repository.incrementViews(postId)
        }
    }

    fun addComment(postId: Int, writer: String, content: String) {
        viewModelScope.launch {
            val normalizedWriter = writer.trim().ifBlank { "익명" }
            val normalizedContent = content.trim()
            if (normalizedContent.isNotEmpty()) {
                repository.insertComment(
                    Comment(
                        postId = postId,
                        writer = normalizedWriter,
                        content = normalizedContent
                    )
                )
            }
        }
    }

    fun deleteComment(comment: Comment) {
        viewModelScope.launch {
            repository.deleteComment(comment)
        }
    }
}

class BoardViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BoardViewModel::class.java)) {
            val database = AppDatabase.getDatabase(application)
            val repository = BoardRepository(database.postDao(), database.commentDao())
            return BoardViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BoardRepository(private val postDao: PostDao, private val commentDao: CommentDao) {

    fun getAllPosts(): Flow<List<Post>> = postDao.getAllPosts()

    fun getPostsByCategory(category: String): Flow<List<Post>> {
        return if (category == "전체" || category.isEmpty()) {
            postDao.getAllPosts()
        } else {
            postDao.getPostsByCategory(category)
        }
    }

    fun searchPosts(query: String, category: String = "전체"): Flow<List<Post>> {
        return if (category == "전체" || category.isEmpty()) {
            postDao.searchPosts(query)
        } else {
            postDao.searchPostsByCategory(category, query)
        }
    }

    fun getPostById(id: Int): Flow<Post?> = postDao.getPostById(id)

    suspend fun insertPost(post: Post): Long = postDao.insertPost(post)

    suspend fun updatePost(post: Post) = postDao.updatePost(post)

    suspend fun deletePost(post: Post) {
        commentDao.deleteCommentsForPost(post.id)
        postDao.deletePost(post)
    }

    suspend fun incrementLikes(postId: Int) {
        postDao.incrementLikes(postId)
    }

    suspend fun incrementViews(postId: Int) {
        postDao.incrementViews(postId)
    }

    fun getCommentsForPost(postId: Int): Flow<List<Comment>> = commentDao.getCommentsForPost(postId)

    suspend fun insertComment(comment: Comment): Long {
        val id = commentDao.insertComment(comment)
        postDao.updateCommentsCount(comment.postId)
        return id
    }

    suspend fun deleteComment(comment: Comment) {
        commentDao.deleteComment(comment)
        postDao.updateCommentsCount(comment.postId)
    }

    // Pre-populates the database with some beautiful sample posts if empty
    suspend fun prepopulateIfEmpty() {
        val existing = postDao.getAllPosts().first()
        if (existing.isEmpty()) {
            val samplePosts = listOf(
                Post(
                    title = "Jetpack Compose와 Room DB로 게시판 앱을 완성했습니다! 🎉",
                    content = "안녕하세요 여러분!\n\n이번 프로젝트에서 Jetpack Compose와 Room DB를 사용해 완전한 로컬 게시판 앱을 개발했습니다.\nMaterial 3 디자인 가이드라인을 철저히 준수하여 유려한 UI와 부드러운 애니메이션, 그리고 다크 모드까지 지원합니다.\n\n앱을 둘러보시고 자유롭게 글을 작성하고 댓글을 남겨주세요! 감사합니다.",
                    category = "공지",
                    writer = "개발자민수",
                    likes = 12,
                    views = 45,
                ),
                Post(
                    title = "오늘 점심 메뉴 추천받아요 🍕🍔🍣",
                    content = "안녕하세요! 오늘 점심으로 뭘 먹을지 결정을 못 내리겠네요.\n\n1. 치즈 듬뿍 피자\n2. 육즙 가득 수제버거\n3. 깔끔하고 신선한 초밥\n\n여러분의 선택은 무엇인가요? 댓글로 자유롭게 남겨주세요!",
                    category = "동네소식",
                    writer = "꼬마미식가",
                    likes = 4,
                    views = 18,
                ),
                Post(
                    title = "초보자를 위한 Android Compose 상태 관리 팁 💡",
                    content = "Compose를 처음 시작할 때 상태 관리가 가장 헷갈리실 텐데요, 몇 가지 팁을 정리해 보았습니다.\n\n1. 상태는 단일 진실 공급원(SSOT) 원칙에 따라 ViewModel에서 StateFlow로 관리하는 것이 좋습니다.\n2. Composable 내부에서는 remember { mutableStateOf(...) }를 사용해 UI 내부 상태를 관리하세요.\n3. recomposition 횟수를 줄이기 위해 derivedStateOf를 적극 활용해 보세요.\n\n추가적인 질문이 있다면 언제든 댓글로 남겨주세요!",
                    category = "모임",
                    writer = "코딩마스터",
                    likes = 28,
                    views = 82,
                ),
                Post(
                    title = "Compose Navigation에서 화면 간 데이터를 어떻게 전달하나요?",
                    content = "안녕하세요. Compose Navigation을 사용하고 있는데, 리스트에서 상세 화면으로 이동할 때 Post 객체나 ID를 넘기는 가장 깔끔한 방법이 무엇인지 궁금합니다.\n\nType-safe navigation을 쓰는 게 대세라고 하던데 구체적인 예제가 있을까요?",
                    category = "Q&A",
                    writer = "공부하는학생",
                    likes = 3,
                    views = 15,
                )
            )

            for (post in samplePosts) {
                val postId = postDao.insertPost(post).toInt()
                // Add some initial comments
                if (post.category == "공지") {
                    commentDao.insertComment(Comment(postId = postId, writer = "테스터길동", content = "와! UI가 정말 깔끔하고 예쁘네요. 로컬 DB 덕분에 속도도 엄청 빠릅니다!"))
                    commentDao.insertComment(Comment(postId = postId, writer = "리액트초보", content = "Compose 학습용으로 정말 훌륭한 예제인 것 같습니다. 잘 쓸게요."))
                    postDao.updateCommentsCount(postId)
                } else if (post.category == "동네소식") {
                    commentDao.insertComment(Comment(postId = postId, writer = "버거왕", content = "무조건 수제버거죠! 감자튀김에 쉐이크 조합 강력 추천합니다."))
                    postDao.updateCommentsCount(postId)
                } else if (post.category == "모임") {
                    commentDao.insertComment(Comment(postId = postId, writer = "주니어개발자", content = "derivedStateOf는 항상 헷갈렸는데 꿀팁 감사드립니다! 북마크 해놓고 두고두고 볼게요."))
                    postDao.updateCommentsCount(postId)
                }
            }
        }
    }
}

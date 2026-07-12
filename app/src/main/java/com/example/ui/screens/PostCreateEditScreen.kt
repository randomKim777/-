package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.BoardViewModel
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCreateEditScreen(
    postId: Int?,
    viewModel: BoardViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEditMode = postId != null && postId > 0

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("동네소식") }
    var writer by remember { mutableStateOf("") }

    var showCancelDialog by remember { mutableStateOf(false) }

    // If edit mode, populate fields
    if (isEditMode && postId != null) {
        val postState by viewModel.getPostById(postId).collectAsState()
        LaunchedEffect(postState) {
            val post = postState
            if (post != null) {
                title = post.title
                content = post.content
                category = post.category
                writer = post.writer
            }
        }
    }

    val categories = listOf("공지", "동네소식", "나눔/장터", "모임", "Q&A")

    // Check if user has made any changes
    val hasChanges = title.isNotEmpty() || content.isNotEmpty() || writer.isNotEmpty()

    val handleBackPress = {
        if (hasChanges) {
            showCancelDialog = true
        } else {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "게시글 수정" else "새 글 작성",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBackPress) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "닫기"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "제목을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                            } else if (content.isBlank()) {
                                Toast.makeText(context, "내용을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                            } else {
                                if (isEditMode && postId != null) {
                                    viewModel.updatePost(postId, title, content, category, writer) {
                                        Toast.makeText(context, "게시글이 수정되었습니다.", Toast.LENGTH_SHORT).show()
                                        onNavigateBack()
                                    }
                                } else {
                                    viewModel.createPost(title, content, category, writer) {
                                        Toast.makeText(context, "게시글이 등록되었습니다.", Toast.LENGTH_SHORT).show()
                                        onNavigateBack()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("save_post_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "완료",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Category Selector Label
            Text(
                text = "게시판 카테고리",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Horizontal Category Selector buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .testTag("create_post_category_selector"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = category == cat
                    val containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    }
                    val contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val borderStroke = if (isSelected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    Surface(
                        onClick = { category = cat },
                        shape = RoundedCornerShape(12.dp),
                        color = containerColor,
                        contentColor = contentColor,
                        border = borderStroke,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("category_select_$cat")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = cat,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Writer Input Field
            Text(
                text = "작성자 닉네임",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = writer,
                onValueChange = { writer = it },
                placeholder = { Text("닉네임을 입력하세요 (미입력 시 '익명')", fontSize = 14.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("post_writer_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Title Input Field
            Text(
                text = "제목",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("제목을 입력하세요", fontSize = 14.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("post_title_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Content Input Field
            Text(
                text = "내용",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("게시글 내용을 자유롭게 입력하세요...", fontSize = 14.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(bottom = 24.dp)
                    .testTag("post_content_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Large bottom button to save
            Button(
                onClick = {
                    if (title.isBlank()) {
                        Toast.makeText(context, "제목을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                    } else if (content.isBlank()) {
                        Toast.makeText(context, "내용을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                    } else {
                        if (isEditMode && postId != null) {
                            viewModel.updatePost(postId, title, content, category, writer) {
                                Toast.makeText(context, "게시글이 수정되었습니다.", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        } else {
                            viewModel.createPost(title, content, category, writer) {
                                Toast.makeText(context, "게시글이 등록되었습니다.", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_post_large_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isEditMode) "게시글 수정 완료" else "게시글 등록하기",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }

    // Unsaved Changes Exit Prompt
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("작성 취소") },
            text = { Text("작성 중이던 내용이 있습니다. 정말로 나가시겠습니까? 작성된 내용은 저장되지 않습니다.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("나가기", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("계속 작성")
                }
            }
        )
    }
}

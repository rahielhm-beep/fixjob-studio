package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CodeFile
import com.example.model.FileLanguage
import com.example.ui.theme.EditorBackground
import com.example.ui.theme.EditorCommentColor
import com.example.ui.theme.EditorKeywordColor
import com.example.ui.theme.EditorLineNumber
import com.example.ui.theme.EditorStringColor
import com.example.ui.theme.EditorSurface
import com.example.ui.theme.EditorTagColor
import com.example.ui.theme.EditorText
import com.example.ui.theme.EmeraldSuccess

@Composable
fun CodeViewerCard(
    file: CodeFile,
    isRecentlyCopied: Boolean,
    onCopyFile: (CodeFile) -> Unit,
    onShareFile: (CodeFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lines = remember(file.id, file.content) { file.content.split('\n') }
    val listState = rememberLazyListState()
    val horizontalScroll: ScrollState = rememberScrollState()

    LaunchedEffect(file.id) {
        listState.scrollToItem(0)
        horizontalScroll.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(EditorBackground)
            .border(1.dp, EditorSurface, RoundedCornerShape(16.dp))
    ) {
        // Editor Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageBadge(language = file.language)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.fileName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${file.lineCount} lines · ${file.formattedSize}",
                        color = EditorCommentColor,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onShareFile(file) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share_file),
                        tint = EditorText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Button(
                    onClick = { onCopyFile(file) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecentlyCopied) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_file_button")
                ) {
                    AnimatedContent(
                        targetState = isRecentlyCopied,
                        label = "copy_btn_state"
                    ) { copied ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_file),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(if (copied) R.string.action_copied else R.string.action_copy_file),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // File Purpose Subheader
        Text(
            text = file.roleDescription,
            color = EditorCommentColor,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorBackground)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        HorizontalDivider(color = EditorSurface, thickness = 1.dp)

        // Scrollable Code Content with Pinned Line Numbers
        SelectionContainer(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                itemsIndexed(
                    items = lines,
                    key = { index, _ -> "${file.id}_$index" }
                ) { index, line ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(4, ' '),
                            color = EditorLineNumber,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.width(38.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(horizontalScroll)
                        ) {
                            Text(
                                text = line.ifEmpty { " " },
                                color = lineColorFor(line, file.language),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageBadge(language: FileLanguage) {
    val bgColor = when (language) {
        FileLanguage.HTML -> Color(0xFFEA580C).copy(alpha = 0.2f)
        FileLanguage.CSS -> Color(0xFF0284C7).copy(alpha = 0.2f)
        FileLanguage.JS -> Color(0xFFEAB308).copy(alpha = 0.2f)
    }
    val textColor = when (language) {
        FileLanguage.HTML -> Color(0xFFFB923C)
        FileLanguage.CSS -> Color(0xFF38BDF8)
        FileLanguage.JS -> Color(0xFFFACC15)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = language.badge,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

private fun lineColorFor(line: String, language: FileLanguage): Color {
    val trimmed = line.trimStart()
    if (trimmed.startsWith("//") || trimmed.startsWith("<!--") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
        return EditorCommentColor
    }
    return when (language) {
        FileLanguage.HTML -> {
            if (trimmed.startsWith("<")) EditorTagColor else EditorText
        }
        FileLanguage.CSS -> {
            if (trimmed.startsWith(".") || trimmed.startsWith("@") || trimmed.endsWith("{")) EditorTagColor
            else if (trimmed.contains(":")) EditorStringColor
            else EditorText
        }
        FileLanguage.JS -> {
            if (trimmed.startsWith("function ") || trimmed.startsWith("const ") || trimmed.startsWith("let ") || trimmed.startsWith("return ")) {
                EditorKeywordColor
            } else {
                EditorText
            }
        }
    }
}

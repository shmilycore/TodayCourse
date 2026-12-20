package com.todaycourse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.core.Grade
import com.todaycourse.app.core.GradeInsights
import com.todaycourse.app.core.gradeInsightsOf
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import java.util.Locale

@Composable
fun GradesScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    listState: LazyListState,
    onOpenLogin: () -> Unit,
) {
    val colors = AppTheme.colors
    val grades = controller.state.grades
    val insights = remember(grades) { gradeInsightsOf(grades) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = scaffoldPadding.calculateTopPadding() + 4.dp,
            bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "grades-header") {
            PageTitle(
                title = "成绩",
                subtitle = if (grades.isEmpty()) {
                    "从教务同步后，成绩与加权统计会出现在这里。"
                } else {
                    "共 ${insights.count} 条记录 · 加权平均只统计百分制成绩"
                },
            )
        }

        if (grades.isEmpty()) {
            item(key = "grades-empty") {
                EmptyStateCard(
                    title = "还没有成绩",
                    body = "从教务同步本学期的成绩。所有成绩与统计都在本机计算，不会上传到任何服务器。",
                    actionLabel = "从教务同步",
                    onAction = onOpenLogin,
                )
            }
            return@LazyColumn
        }

        item(key = "grades-summary") {
            GradeSummaryCard(insights)
        }
        item(key = "grades-distribution") {
            GradeDistributionCard(insights)
        }
        item(key = "grades-list-label") {
            SectionLabel("课程成绩", modifier = Modifier.padding(top = 8.dp))
        }
        itemsIndexed(grades, key = { index, grade -> "grade-${grade.id}-$index" }) { _, grade ->
            GradeRowCard(grade)
        }
    }
}

private fun formatTwo(value: Double?): String =
    if (value == null) "—" else String.format(Locale.ROOT, "%.2f", value)

private fun formatCredit(value: Double): String {
    val rounded = Math.round(value * 10.0) / 10.0
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
}

@Composable
private fun GradeSummaryCard(insights: GradeInsights) {
    val colors = AppTheme.colors
    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 20) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "加权平均",
                    color = colors.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = formatTwo(insights.weightedAverage),
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.ink,
                    fontSize = 44.sp,
                    lineHeight = 50.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (insights.weightedAverage == null) "暂无百分制成绩" else "百分制课程按学分加权",
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "平均绩点",
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
                Text(
                    text = formatTwo(insights.averagePoint),
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.accent,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "通过学分 ${formatCredit(insights.passedCredits)} / ${formatCredit(insights.totalCredits)}",
                    modifier = Modifier.padding(top = 8.dp),
                    color = colors.inkSoft,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 18.dp, bottom = 14.dp),
            thickness = 1.dp,
            color = colors.hairline,
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryStat(
                label = "已通过",
                value = "${insights.passedCount}",
                unit = "门",
                modifier = Modifier.weight(1f),
                valueColor = colors.ink,
            )
            SummaryStat(
                label = "未通过",
                value = "${insights.failedCount}",
                unit = "门",
                modifier = Modifier.weight(1f),
                valueColor = if (insights.failedCount > 0) colors.danger else colors.ink,
            )
            SummaryStat(
                label = "百分制",
                value = "${insights.numericCount}",
                unit = "门",
                modifier = Modifier.weight(1f),
                valueColor = colors.ink,
            )
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    unit: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = valueColor,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = unit,
                modifier = Modifier.padding(start = 3.dp, bottom = 2.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun GradeDistributionCard(insights: GradeInsights) {
    val colors = AppTheme.colors
    val maxCount = insights.distribution.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 18) {
        Text(
            text = "成绩分布",
            color = colors.ink,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "百分制课程各分数段门数",
            modifier = Modifier.padding(top = 2.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Column(
            modifier = Modifier.padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (bucket in insights.distribution) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = bucket.label,
                        modifier = Modifier.width(54.dp),
                        color = colors.inkSoft,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.raised),
                    ) {
                        if (bucket.count > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(bucket.count.toFloat() / maxCount.toFloat())
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.accent),
                            )
                        }
                    }
                    Text(
                        text = bucket.count.toString(),
                        modifier = Modifier
                            .width(28.dp)
                            .padding(start = 8.dp),
                        color = colors.ink,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeRowCard(grade: Grade) {
    val colors = AppTheme.colors
    val numericScore = grade.score.trim().toDoubleOrNull()
    val failed = numericScore != null && numericScore < 60.0
    val scoreColor = when {
        failed -> colors.danger
        grade.score.isBlank() -> colors.inkMuted
        else -> colors.ink
    }
    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 14) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = grade.name.ifBlank { "未命名课程" },
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = ArrayList<String>()
                grade.credit.takeIf { it.isNotBlank() }?.let { meta.add("学分 $it") }
                grade.point.takeIf { it.isNotBlank() }?.let { meta.add("绩点 $it") }
                grade.kind.takeIf { it.isNotBlank() }?.let { meta.add(it) }
                grade.term.takeIf { it.isNotBlank() }?.let { meta.add(it) }
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta.joinToString(" · "),
                        modifier = Modifier.padding(top = 4.dp),
                        color = colors.inkMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
            Text(
                text = grade.score.ifBlank { "—" },
                modifier = Modifier.padding(start = 14.dp),
                color = scoreColor,
                fontSize = if (grade.score.length <= 5) 21.sp else 16.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}
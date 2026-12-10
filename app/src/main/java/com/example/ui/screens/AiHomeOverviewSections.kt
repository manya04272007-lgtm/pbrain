package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiCourseOverviewInfo

@Composable
internal fun AiHomeOverviewSections(info: AiCourseOverviewInfo) {
  Text(
    text = "Complete Overview of Artificial Intelligence",
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    color = Color(0xFF0F172A),
    modifier = Modifier.testTag("ai_intro_section_header")
  )

  info.introTopics.forEach { topic ->
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ai_intro_card_${topic.number}")
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
            Text(
              text = "#${topic.number}",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFFB45309),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = topic.title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = Color(0xFF0F172A)
          )
        }
        Text(
          text = topic.summary,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFF334155)
        )
        topic.keyPoints.forEach { AiHomeBulletPoint(text = it) }
      }
    }
  }

  AiHomeSectionCard(
    title = "AI vs Machine Learning vs Deep Learning vs Data Science",
    icon = Icons.Default.CompareArrows,
    accent = Color(0xFF4F46E5)
  ) {
    info.paradigmComparison.forEachIndexed { idx, row ->
      if (idx > 0) {
        HorizontalDivider(
          color = Color(0xFFF1F5F9),
          modifier = Modifier.padding(vertical = 6.dp)
        )
      }
      Text(
        text = row.aspect,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = Color(0xFF0F172A)
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "AI: ${row.artificialIntelligence}",
        fontSize = 12.sp,
        color = Color(0xFFB45309),
        fontWeight = FontWeight.SemiBold
      )
      Text(text = "ML: ${row.machineLearning}", fontSize = 12.sp, color = Color(0xFF475569))
      Text(text = "DL: ${row.deepLearning}", fontSize = 12.sp, color = Color(0xFF1E40AF))
      Text(text = "DS: ${row.dataScience}", fontSize = 12.sp, color = Color(0xFF065F46))
    }
  }

  AiHomeSectionCard(
    title = "Evolution & Milestones of AI",
    icon = Icons.Default.History,
    accent = Color(0xFF2563EB)
  ) {
    info.evolutionTimeline.forEach { milestone ->
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = milestone.milestoneName,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 13.5.sp,
              color = Color(0xFF78350F)
            )
            Text(
              text = milestone.year,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFFD97706)
            )
          }
          Text(
            text = milestone.pioneers,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF475569)
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(text = milestone.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
          Spacer(modifier = Modifier.height(4.dp))
          milestone.highlights.forEach { AiHomeBulletPoint(text = it) }
        }
      }
    }
  }

  AiHomeSectionCard(
    title = "Five Core Pillars of AI",
    icon = Icons.Default.CheckCircle,
    accent = Color(0xFF059669)
  ) {
    info.pillarsOfAi.forEach { (pillar, desc) ->
      Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
          text = "• $pillar",
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = Color(0xFF0F172A)
        )
        Text(
          text = desc,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = Color(0xFF475569),
          modifier = Modifier.padding(start = 10.dp)
        )
      }
    }
  }

  AiHomeSectionCard(
    title = "Real-World Applications & Setup",
    icon = Icons.Default.School,
    accent = Color(0xFFD97706)
  ) {
    info.applications.forEach { (domain, examples) ->
      Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
          text = domain,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = Color(0xFF0F172A)
        )
        Text(text = examples, fontSize = 12.5.sp, color = Color(0xFF475569))
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Default.Build,
        contentDescription = null,
        tint = Color(0xFF0F172A),
        modifier = Modifier.size(16.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "Python & AI Tooling Setup",
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        color = Color(0xFF0F172A)
      )
    }
    info.pythonAndToolsSetup.forEach { (heading, detail) ->
      Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
          text = heading,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = Color(0xFFB45309)
        )
        Text(
          text = detail,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = Color(0xFF334155)
        )
      }
    }
  }
}

@Composable
private fun AiHomeSectionCard(
  title: String,
  icon: ImageVector,
  accent: Color,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 15.5.sp,
          color = Color(0xFF0F172A)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      content()
    }
  }
}

@Composable
private fun AiHomeBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}

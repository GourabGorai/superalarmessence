package com.outstanding.essencesuperalarm.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.R
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

private const val PORTFOLIO_URL = "https://top-noreen-1nothing1-342d4c0b.koyeb.app/"
private const val CURRENT_PROJECT_NAME = "Essence Super Alarm"

private val ScholarGold = Color(0xFFFFB300)
private val IconBoxBg = Color(0xFF2C2C2E)
private val BodyTextColor = Color(0xFFCCCCCC)
private val BadgeTextColor = Color(0xFFE0E0E0)
private val ProjectChipText = Color(0xFFDDDDDD)

private val FeaturedProjects = listOf(
    CURRENT_PROJECT_NAME,
    "Essence File Manager",
    "DOTBeats Music",
    "Brag Board",
    "Face & Hand Gesture Controls",
    "Image Recognition System",
    "Crypto Predictor",
    "Stock Price Predictor",
    "Portfolio Platform"
)

private val SkillsAndInterests = listOf(
    "Kotlin & Jetpack Compose",
    "ML Kit Vision",
    "Python",
    "Java",
    "Django",
    "Flask",
    "Machine Learning (CNNs, YOLO)",
    "Full-Stack Dev",
    "Interactive UI Design",
    "Tech Innovation"
)

@Composable
fun AboutDeveloperScreen(
    onBackClicked: () -> Unit
) {
    val context = LocalContext.current
    val versionName = remember(context) {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ABOUT DEVELOPER",
                    color = NothingTextWhite,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp
                )
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Developer Photo Frame (full image visible without cropping)
                val developerPainter = painterResource(id = R.drawable.developer_image)
                val intrinsicSize = developerPainter.intrinsicSize
                val photoAspectRatio = if (
                    intrinsicSize.width.isFinite() &&
                    intrinsicSize.height.isFinite() &&
                    intrinsicSize.height > 0f
                ) {
                    (intrinsicSize.width / intrinsicSize.height).coerceIn(0.5f, 2.0f)
                } else {
                    0.82f
                }

                Box(
                    modifier = Modifier
                        .height(180.dp)
                        .aspectRatio(photoAspectRatio)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NothingCardBg)
                        .border(1.dp, NothingBorder, RoundedCornerShape(18.dp))
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = developerPainter,
                        contentDescription = "Developer Photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(15.dp))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Name & Title
                Text(
                    text = "Gourab Gorai",
                    color = NothingTextWhite,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Lead Designer & Software Engineer",
                    color = NothingRedAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Reliance Foundation Scholar Badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NothingCardBg)
                        .border(1.dp, NothingBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = "Scholarship",
                        tint = ScholarGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reliance Foundation Undergraduate Scholar",
                        color = BadgeTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Organization Affiliation Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NothingCardBg)
                        .border(1.dp, NothingBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.outstanding_koders_logo),
                            contentDescription = "Outstanding Koders",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Outstanding Koders",
                            color = NothingTextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Organization & Creative Studio",
                            color = NothingTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                // ABOUT Section
                SectionHeader(title = "ABOUT", topSpacing = 18.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "A driven computer science professional with a strong foundation in software engineering and intelligent applications. Passionate about solving real-world problems and creating tactile, privacy-focused digital experiences — including $CURRENT_PROJECT_NAME, combining minimalist dot-matrix design with smart wake-up missions and on-device AI object scanning.",
                    color = BodyTextColor,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                // ACADEMICS Section
                SectionHeader(title = "ACADEMICS", topSpacing = 16.dp)
                Spacer(modifier = Modifier.height(6.dp))
                InfoDetailCard(
                    icon = Icons.Default.School,
                    title = "Master of Computer Applications (MCA)",
                    subtitle = "Maulana Abul Kalam Azad University of Technology (MAKAUT)"
                )
                Spacer(modifier = Modifier.height(8.dp))
                InfoDetailCard(
                    icon = Icons.Default.School,
                    title = "Bachelor of Computer Application (BCA)",
                    subtitle = "Dr. B.C. Roy Academy of Professional Courses (Class of 2025)"
                )

                // EXPERIENCE & INTERNSHIPS Section
                SectionHeader(title = "EXPERIENCE & INTERNSHIPS", topSpacing = 16.dp)
                Spacer(modifier = Modifier.height(6.dp))
                InfoDetailCard(
                    icon = Icons.Default.Work,
                    title = "AI / ML Virtual Internship",
                    subtitle = "TechSaksham (Supported by Microsoft & SAP)"
                )
                Spacer(modifier = Modifier.height(8.dp))
                InfoDetailCard(
                    icon = Icons.Default.Work,
                    title = "Python Full Stack Internship",
                    subtitle = "Infosys Springboard"
                )

                // FEATURED PROJECTS Section
                SectionHeader(title = "FEATURED PROJECTS", topSpacing = 16.dp)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeaturedProjects.forEach { project ->
                        val isCurrentApp = project == CURRENT_PROJECT_NAME
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCurrentApp) NothingRedAccent.copy(alpha = 0.14f) else NothingCardBg
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isCurrentApp) NothingRedAccent.copy(alpha = 0.65f) else NothingBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = project,
                                color = if (isCurrentApp) NothingRedAccent else ProjectChipText,
                                fontSize = 11.5.sp,
                                fontWeight = if (isCurrentApp) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // PROFICIENCIES & INTERESTS Section
                SectionHeader(title = "PROFICIENCIES & INTERESTS", topSpacing = 16.dp)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkillsAndInterests.forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NothingDarkSurface)
                                .border(1.dp, NothingBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = skill,
                                color = NothingTextSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Interactive Portfolio Link Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NothingRedAccent)
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, PORTFOLIO_URL.toUri())
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "Unable to open portfolio link",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Portfolio Website",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Visit Full Online Portfolio",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Link",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // App Version Footer
                Text(
                    text = "$CURRENT_PROJECT_NAME • v$versionName",
                    color = NothingTextSecondary.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    topSpacing: androidx.compose.ui.unit.Dp
) {
    Spacer(modifier = Modifier.height(topSpacing))
    Text(
        text = title,
        color = NothingTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.2.sp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun InfoDetailCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border(1.dp, palette.border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(IconBoxBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NothingRedAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = NothingTextWhite,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = NothingTextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
    }
}

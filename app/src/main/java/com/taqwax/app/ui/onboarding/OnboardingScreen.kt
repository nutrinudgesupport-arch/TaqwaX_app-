package com.taqwax.app.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.components.PageIndicator
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.components.TaqwaXSecondaryButton
import com.taqwax.app.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val gradientColors: List<Color>,
    val glowColor: Color,
)

private val onboardingPages = listOf(
    OnboardingPage(
        emoji = "🛡️",
        title = "Digital Protection",
        subtitle = "Powered by Faith",
        description = "TaqwaX blocks harmful content at the network level, keeping your digital world clean and secure.",
        gradientColors = listOf(Emerald950.copy(alpha = 0.4f), DarkBackground),
        glowColor = Emerald500,
    ),
    OnboardingPage(
        emoji = "🔒",
        title = "App Guard",
        subtitle = "Control Your Environment",
        description = "Block distracting and harmful apps instantly. TaqwaX monitors and restricts access to keep you focused.",
        gradientColors = listOf(Teal800.copy(alpha = 0.3f), DarkBackground),
        glowColor = Teal500,
    ),
    OnboardingPage(
        emoji = "🌙",
        title = "Night Lock",
        subtitle = "Schedule Your Protection",
        description = "Set automatic protection schedules during vulnerable hours. Sleep peacefully knowing you're guarded.",
        gradientColors = listOf(DeepNavy.copy(alpha = 0.5f), DarkBackground),
        glowColor = SemanticInfo,
    ),
    OnboardingPage(
        emoji = "🤝",
        title = "Accountability",
        subtitle = "Strength In Unity",
        description = "Invite a trusted partner who gets notified if protection is bypassed. Together, you're stronger.",
        gradientColors = listOf(Emerald900.copy(alpha = 0.3f), DarkBackground),
        glowColor = Emerald400,
    ),
)

@Composable
fun OnboardingScreen(
    onNavigateToIdentity: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.size - 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            OnboardingPageContent(
                page = onboardingPages[page],
            )
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = Dimensions.screenPaddingHorizontal)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PageIndicator(
                pageCount = onboardingPages.size,
                currentPage = pagerState.currentPage,
            )

            Spacer(Modifier.height(32.dp))

            AnimatedContent(
                targetState = isLastPage,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                },
                label = "button_transition"
            ) { lastPage ->
                if (lastPage) {
                    TaqwaXPrimaryButton(
                        text = "Get Started",
                        onClick = onNavigateToIdentity,
                        gradientColors = listOf(Emerald600, Emerald500),
                    )
                } else {
                    Column {
                        TaqwaXPrimaryButton(
                            text = "Next",
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                        TaqwaXSecondaryButton(
                            text = "Skip",
                            onClick = onNavigateToIdentity,
                            borderColor = Neutral600,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "page_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(page.gradientColors)
            )
            .drawBehind {
                drawCircle(
                    color = page.glowColor.copy(alpha = glowAlpha),
                    radius = size.width * 0.5f,
                    center = Offset(size.width / 2f, size.height * 0.35f),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimensions.screenPaddingHorizontal)
                .padding(top = 120.dp, bottom = 180.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Emoji hero
            Text(
                text = page.emoji,
                fontSize = 80.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(40.dp))

            // Title
            Text(
                text = page.title,
                style = TaqwaXTheme.typography.displayMedium,
                color = Neutral50,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            // Subtitle
            Text(
                text = page.subtitle,
                style = TaqwaXTheme.typography.headlineSmall,
                color = page.glowColor,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            // Description
            Text(
                text = page.description,
                style = TaqwaXTheme.typography.bodyLarge,
                color = Neutral400,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
            )
        }
    }
}

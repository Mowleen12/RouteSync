package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.UserRole
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.RouteSyncBackButton
import com.example.ui.components.RouteSyncCenteredContainer
import com.example.ui.components.RouteSyncLabeledField
import com.example.ui.components.RouteSyncPill
import com.example.ui.components.RouteSyncPrimaryButton
import com.example.ui.components.RouteSyncTertiaryButton
import com.example.ui.components.tabular
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RouteSyncUiState
import kotlinx.coroutines.delay

// 01 — SplashScreen
@Composable
fun SplashScreen(
    onFinish: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1600L)
        onFinish()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_dot")
    val dotOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dotOffset",
    )

    RouteSyncCenteredContainer(
        modifier = Modifier
            .background(Graphite)
            .clickable { onFinish() }
            .testTag("splash_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "URBAN MOTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = LightSage,
                )
                Text(
                    text = "v2.4",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = LightSage,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val basePath = Path().apply {
                        moveTo(w * 0.03f, h * 0.72f)
                        cubicTo(w * 0.22f, h * 0.72f, w * 0.30f, h * 0.25f, w * 0.52f, h * 0.25f)
                        cubicTo(w * 0.72f, h * 0.25f, w * 0.80f, h * 0.72f, w * 0.97f, h * 0.32f)
                    }
                    drawPath(
                        path = basePath,
                        color = SurfaceDarkElevated,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    val activePath = Path().apply {
                        moveTo(w * 0.03f, h * 0.72f)
                        cubicTo(w * 0.22f, h * 0.72f, w * 0.30f, h * 0.25f, w * 0.52f, h * 0.25f)
                        cubicTo(w * 0.64f, h * 0.25f, w * 0.70f, h * 0.40f, w * 0.77f, h * 0.48f)
                    }
                    drawPath(
                        path = activePath,
                        color = ElectricLime,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawCircle(color = WarmIvory, radius = 5.dp.toPx(), center = Offset(w * 0.03f, h * 0.72f))
                    drawCircle(color = ElectricLime, radius = 4.dp.toPx(), center = Offset(w * 0.52f, h * 0.25f))
                    val animatedCenter = Offset(w * 0.77f + dotOffset, h * 0.48f)
                    drawCircle(color = ElectricLime, radius = 8.dp.toPx(), center = animatedCenter)
                    drawCircle(color = Graphite, radius = 3.dp.toPx(), center = animatedCenter)
                    drawCircle(color = MutedSage, radius = 5.dp.toPx(), center = Offset(w * 0.97f, h * 0.32f))
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricLime),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsBus,
                                contentDescription = "RouteSync Logo",
                                tint = Graphite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = "RouteSync",
                            style = MaterialTheme.typography.displayLarge,
                            color = PureWhite,
                        )
                    }
                    Text(
                        text = "Your Journey. Connected.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ElectricLime,
                    )
                }
            }

            Column {
                HorizontalDivider(color = SurfaceDarkElevated, thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Institutional Mobility Platform",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightSage,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ElectricLime),
                        )
                        Text(
                            text = "Syncing",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                        )
                    }
                }
            }
        }
    }
}

// 02 — WelcomeScreen
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit,
) {
    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BrandLogoBadge(darkContainer = true)
                    Text(
                        text = "RouteSync",
                        style = MaterialTheme.typography.titleMedium,
                        color = Graphite,
                    )
                }
                RouteSyncPill(
                    text = "Campus & Corporate",
                    containerColor = LightSage,
                    contentColor = OnSurfaceMuted,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderGrey),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_bus_1796467941563),
                        contentDescription = "Minimalist transit bus moving along an electric lime route",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Your daily journey, simplified.",
                        style = MaterialTheme.typography.displayMedium,
                        color = Graphite,
                    )
                    Text(
                        text = "Live bus tracking, daily transport attendance, and direct driver updates for students, faculty, and office teams.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RouteSyncPrimaryButton(
                    text = "Get Started",
                    onClick = onGetStarted,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    testTag = "get_started_button",
                )
                RouteSyncTertiaryButton(
                    text = "Login",
                    onClick = onLogin,
                    testTag = "welcome_login_button",
                )
            }
        }
    }
}

// 03 — InstitutionSelectionScreen
@Composable
fun InstitutionSelectionScreen(
    uiState: RouteSyncUiState,
    onSearchChange: (String) -> Unit,
    onSelectInstitution: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onBack)
                    Text(
                        text = "Step 1 of 3",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Select your institution",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "Find your school, university, or corporate campus to connect to your assigned routes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                RouteSyncLabeledField(
                    label = "Search institution or code",
                    value = uiState.institutionSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = "Search by name or code",
                    leadingIcon = Icons.Filled.Search,
                    testTag = "institution_search_input",
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.filteredInstitutions.forEach { inst ->
                        val selected = inst.id == uiState.selectedInstitutionId
                        Surface(
                            onClick = { onSelectInstitution(inst.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) Graphite else PureWhite,
                            border = BorderStroke(1.dp, if (selected) Graphite else BorderGrey),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("institution_card_${inst.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) ElectricLime else LightSage),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = inst.initials,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) Graphite else OnSurfaceMuted,
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = inst.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) PureWhite else Graphite,
                                        )
                                        Text(
                                            text = "${inst.type} • Code: ${inst.code}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) LightSage else OnSurfaceMuted,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,
                                    contentDescription = if (selected) "Selected" else "Select",
                                    tint = if (selected) ElectricLime else OnSurfaceMuted,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RouteSyncPrimaryButton(
                text = "Continue with ${uiState.selectedInstitution.name}",
                onClick = onContinue,
                testTag = "institution_continue_button",
            )
        }
    }
}

// 04 — RoleSelectionScreen
@Composable
fun RoleSelectionScreen(
    uiState: RouteSyncUiState,
    onSelectRole: (UserRole) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onBack)
                    Text(
                        text = "Step 2 of 3",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${uiState.selectedInstitution.name} • ${uiState.selectedInstitution.code}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Text(
                        text = "How do you travel?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "Choose your institutional role to load the right workspace.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    UserRole.entries.forEach { role ->
                        val selected = role == uiState.selectedRole
                        val icon = when (role) {
                            UserRole.STUDENT -> Icons.Filled.School
                            UserRole.FACULTY -> Icons.Filled.Badge
                            UserRole.DRIVER -> Icons.Filled.DirectionsBus
                        }
                        Surface(
                            onClick = { onSelectRole(role) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) Graphite else PureWhite,
                            border = BorderStroke(1.dp, if (selected) Graphite else BorderGrey),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("role_card_${role.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) ElectricLime else LightSage),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = Graphite,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = role.title,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = if (selected) PureWhite else Graphite,
                                        )
                                        Text(
                                            text = role.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) LightSage else OnSurfaceMuted,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = if (selected) ElectricLime else OnSurfaceMuted,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RouteSyncPrimaryButton(
                text = "Continue as ${uiState.selectedRole.title}",
                onClick = onContinue,
                testTag = "role_continue_button",
            )
        }
    }
}

// 05 — LoginScreen
@Composable
fun LoginScreen(
    uiState: RouteSyncUiState,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onLoginSubmit: () -> Unit,
    onLoginWithOtp: () -> Unit,
    isSigningIn: Boolean = false,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onBack)
                    RouteSyncPill(
                        text = uiState.selectedInstitution.name,
                        containerColor = LightSage,
                        contentColor = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sign in to RouteSync",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "Sign in with your institution-registered email address (${uiState.selectedRole.title}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                if (uiState.resetPasswordSuccess) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LimeSoft,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Graphite,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Password updated. You can now sign in with your new credentials.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Graphite,
                            )
                        }
                    }
                }

                RouteSyncLabeledField(
                    label = "Institution email address",
                    value = uiState.loginIdentifier,
                    onValueChange = onIdentifierChange,
                    testTag = "login_identifier_input",
                )

                RouteSyncLabeledField(
                    label = "Password",
                    value = uiState.loginPassword,
                    onValueChange = onPasswordChange,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingHeaderContent = {
                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = Graphite,
                            modifier = Modifier
                                .clickable { onForgotPassword() }
                                .padding(vertical = 4.dp)
                                .testTag("forgot_password_link"),
                        )
                    },
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = OnSurfaceMuted,
                            )
                        }
                    },
                    testTag = "login_password_input",
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    RouteSyncPrimaryButton(
                        text = if (isSigningIn) "Connecting..." else "Login",
                        onClick = onLoginSubmit,
                        enabled = !isSigningIn && uiState.loginIdentifier.isNotBlank() && uiState.loginPassword.isNotBlank(),
                        testTag = "login_submit_button",
                    )
                    RouteSyncTertiaryButton(
                        text = "Login with 6-digit OTP",
                        onClick = onLoginWithOtp,
                        icon = Icons.Filled.Sms,
                        testTag = "login_otp_button",
                    )
                }
            }

            Column {
                HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Accounts are provisioned by your institution transport office.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

// 06 — OtpVerificationScreen
@Composable
fun OtpVerificationScreen(
    uiState: RouteSyncUiState,
    onDigitChange: (Int, String) -> Unit,
    onResendOtp: () -> Unit,
    onBack: () -> Unit,
    onVerify: () -> Unit,
) {
    val minutes = uiState.otpSecondsRemaining / 60
    val seconds = uiState.otpSecondsRemaining % 60
    val timerText = "%02d:%02d".format(minutes, seconds)

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onBack)
                    RouteSyncPill(
                        text = "SMS Sent",
                        containerColor = LimeSoft,
                        contentColor = Graphite,
                        borderColor = BorderGrey,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Verify your number",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "Enter the 6-digit verification code sent to +91 98104 •••12.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.otpDigits.forEachIndexed { index, digit ->
                        val filled = digit.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhite)
                                .border(
                                    width = if (filled) 2.dp else 1.dp,
                                    color = if (filled) Graphite else BorderGrey,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicTextField(
                                value = digit,
                                onValueChange = { onDigitChange(index, it) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.headlineMedium.tabular().copy(
                                    color = Graphite,
                                    textAlign = TextAlign.Center,
                                ),
                                cursorBrush = SolidColor(Graphite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_box_$index"),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.Center) {
                                        if (digit.isEmpty()) {
                                            Text(
                                                text = "•",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MutedSage,
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ElectricLime),
                            )
                            Text(
                                text = "Code expires in $timerText",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = Graphite,
                            )
                        }
                        Text(
                            text = "Resend OTP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = Graphite,
                            modifier = Modifier
                                .clickable { onResendOtp() }
                                .padding(4.dp)
                                .testTag("resend_otp_button"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RouteSyncPrimaryButton(
                text = "Verify & Continue",
                onClick = onVerify,
                testTag = "verify_otp_button",
            )
        }
    }
}

// 07 — PermissionsScreen
@Composable
fun PermissionsScreen(
    uiState: RouteSyncUiState,
    onUpdatePermissions: (Boolean, Boolean) -> Unit,
    onLocationDeniedNavigate: () -> Unit,
    onContinue: () -> Unit,
) {
    val context = LocalContext.current

    fun checkLocationGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun checkNotificationsGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    var locAllowed by remember { mutableStateOf(checkLocationGranted() || uiState.locationGranted) }
    var notifAllowed by remember { mutableStateOf(checkNotificationsGranted() || uiState.notificationGranted) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] ?: checkLocationGranted()
        val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] ?: checkLocationGranted()
        val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result[Manifest.permission.POST_NOTIFICATIONS] ?: checkNotificationsGranted()
        } else {
            true
        }
        locAllowed = fine || coarse
        notifAllowed = notif
        onUpdatePermissions(locAllowed, notifAllowed)
        if (!locAllowed) {
            onLocationDeniedNavigate()
        }
    }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DEVICE ACCESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Text(
                        text = "Step 3 of 3",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Stay connected on every trip",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "RouteSync uses location and alerts strictly for active institutional transport.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                PermissionCard(
                    icon = Icons.Filled.LocationOn,
                    title = "Location Access",
                    description = "Shows your walking distance to ${uiState.pickupStop} pickup and accurate bus ETAs. Location is never tracked outside active trips.",
                    allowed = locAllowed,
                    onClick = {
                        val perms = buildList {
                            add(Manifest.permission.ACCESS_FINE_LOCATION)
                            add(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }.toTypedArray()
                        permissionLauncher.launch(perms)
                    },
                    testTag = "permission_location_card",
                )

                PermissionCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = "Notification Access",
                    description = "Delivers bus approaching alerts, delay notices, and morning attendance reminders.",
                    allowed = notifAllowed,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                        } else {
                            notifAllowed = true
                            onUpdatePermissions(locAllowed, true)
                        }
                    },
                    testTag = "permission_notification_card",
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!locAllowed || !notifAllowed) {
                    RouteSyncTertiaryButton(
                        text = "Grant Access",
                        onClick = {
                            val perms = buildList {
                                add(Manifest.permission.ACCESS_FINE_LOCATION)
                                add(Manifest.permission.ACCESS_COARSE_LOCATION)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }.toTypedArray()
                            permissionLauncher.launch(perms)
                        },
                        testTag = "grant_permissions_button",
                    )
                }
                RouteSyncPrimaryButton(
                    text = "Continue to RouteSync",
                    onClick = {
                        onUpdatePermissions(locAllowed, notifAllowed)
                        onContinue()
                    },
                    testTag = "permissions_continue_button",
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    allowed: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Graphite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ElectricLime,
                        modifier = Modifier.size(22.dp),
                    )
                }
                RouteSyncPill(
                    text = if (allowed) "Allowed" else "Tap to Allow",
                    containerColor = if (allowed) ElectricLime else LightSage,
                    contentColor = if (allowed) Graphite else OnSurfaceMuted,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Graphite,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted,
                )
            }
        }
    }
}

// 08 — ForgotResetPasswordScreen
@Composable
fun ForgotResetPasswordScreen(
    uiState: RouteSyncUiState,
    onBack: () -> Unit,
    onCompleteReset: () -> Unit,
) {
    var contact by remember { mutableStateOf(uiState.loginIdentifier) }
    var otp by remember { mutableStateOf("482916") }
    var newPassword by remember { mutableStateOf("••••••••••") }
    var confirmPassword by remember { mutableStateOf("••••••••••") }
    var updatedBannerVisible by remember { mutableStateOf(true) }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onBack)
                    Text(
                        text = "Account Recovery",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceMuted,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Reset your password",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Text(
                        text = "Verify your registered contact with an OTP and set a new password.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }

                RouteSyncLabeledField(
                    label = "Registered email or phone",
                    value = contact,
                    onValueChange = { contact = it },
                    testTag = "reset_contact_input",
                )
                RouteSyncLabeledField(
                    label = "6-digit OTP",
                    value = otp,
                    onValueChange = { otp = it.filter { ch -> ch.isDigit() }.take(6) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    testTag = "reset_otp_input",
                )
                RouteSyncLabeledField(
                    label = "New password",
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "reset_new_password_input",
                )
                RouteSyncLabeledField(
                    label = "Confirm new password",
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "reset_confirm_password_input",
                )

                if (updatedBannerVisible && newPassword == confirmPassword && otp.length == 6) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LimeSoft,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Graphite,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Password updated. You can now sign in with your new credentials.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Graphite,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RouteSyncPrimaryButton(
                text = "Update & Sign In",
                onClick = {
                    updatedBannerVisible = true
                    onCompleteReset()
                },
                enabled = contact.isNotBlank() && otp.length == 6 && newPassword.isNotBlank() && newPassword == confirmPassword,
                testTag = "reset_update_button",
            )
        }
    }
}

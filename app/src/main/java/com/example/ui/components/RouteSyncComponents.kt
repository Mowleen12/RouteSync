package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.navigation.RouteSyncRoutes
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.Coral
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralText
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.WarmIvory

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

fun dialPhoneNumber(context: Context, phone: String) {
    val clean = phone.replace(" ", "")
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun shareTripLocation(context: Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "RouteSync Live Trip Details")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    val chooser = Intent.createChooser(intent, "Share trip with emergency contact").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

@Composable
fun RouteSyncCenteredContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
        ) {
            content()
        }
    }
}

@Composable
fun RouteSyncBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "back_button",
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = modifier
            .size(48.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Graphite,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun RouteSyncPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = "primary_button",
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ElectricLime,
            contentColor = Graphite,
            disabledContainerColor = LightSage,
            disabledContentColor = OnSurfaceMuted,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun RouteSyncSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "secondary_button",
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Graphite,
            contentColor = PureWhite,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RouteSyncTertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "tertiary_button",
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderGrey),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PureWhite,
            contentColor = Graphite,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RouteSyncDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    solid: Boolean = false,
    testTag: String = "destructive_button",
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = if (solid) null else BorderStroke(1.dp, Coral),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (solid) Coral else CoralSoft,
            contentColor = if (solid) Graphite else CoralText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RouteSyncPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    borderColor: Color? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(containerColor)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(9999.dp))
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun RouteSyncLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    trailingHeaderContent: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    testTag: String = "input_field",
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Graphite,
            )
            trailingHeaderContent?.invoke()
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                    )
                }
            } else null,
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = OnSurfaceMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else null,
            trailingIcon = trailingContent,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Graphite),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = Graphite,
                unfocusedBorderColor = BorderGrey,
                cursorColor = Graphite,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
fun RouteSyncUrbanMapCanvas(
    modifier: Modifier = Modifier,
    isFullMap: Boolean = true,
    busProgressFraction: Float = 0.62f,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bus_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(LightSage),
    ) {
        val w = size.width
        val h = size.height

        // Swiss architectural street grid
        val hLines = if (isFullMap) listOf(0.16f, 0.34f, 0.52f, 0.70f, 0.84f) else listOf(0.28f, 0.70f)
        val vLines = if (isFullMap) listOf(0.22f, 0.50f, 0.78f) else listOf(0.25f, 0.66f)
        hLines.forEach { frac ->
            drawLine(
                color = BorderGrey,
                start = Offset(0f, h * frac),
                end = Offset(w, h * frac),
                strokeWidth = 2.dp.toPx(),
            )
        }
        vLines.forEach { frac ->
            drawLine(
                color = BorderGrey,
                start = Offset(w * frac, 0f),
                end = Offset(w * frac, h),
                strokeWidth = 2.dp.toPx(),
            )
        }

        if (isFullMap) {
            val p0 = Offset(w * 0.12f, h * 0.76f)
            val p1 = Offset(w * 0.34f, h * 0.62f)
            val p2 = Offset(w * 0.34f, h * 0.44f)
            val p3 = Offset(w * 0.66f, h * 0.29f)
            val p4 = Offset(w * 0.84f, h * 0.16f)

            val fullPath = Path().apply {
                moveTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
            }
            drawPath(
                path = fullPath,
                color = Graphite,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            val busPos = Offset(
                x = p2.x + (p3.x - p2.x) * busProgressFraction,
                y = p2.y + (p3.y - p2.y) * busProgressFraction,
            )
            val completedPath = Path().apply {
                moveTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(busPos.x, busPos.y)
            }
            drawPath(
                path = completedPath,
                color = ElectricLime,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Stop pins
            listOf(p1, p2, p3).forEach { stop ->
                drawCircle(color = PureWhite, radius = 7.dp.toPx(), center = stop)
                drawCircle(color = Graphite, radius = 7.dp.toPx(), center = stop, style = Stroke(width = 2.5.dp.toPx()))
            }

            // Live bus marker with subtle pulse ring
            drawCircle(
                color = ElectricLime.copy(alpha = 0.35f),
                radius = 18.dp.toPx() * pulseScale,
                center = busPos,
            )
            drawCircle(color = Graphite, radius = 14.dp.toPx(), center = busPos)
            drawCircle(color = ElectricLime, radius = 6.dp.toPx(), center = busPos)

            // Destination marker
            drawCircle(color = Coral, radius = 10.dp.toPx(), center = p4)
            drawCircle(color = PureWhite, radius = 4.dp.toPx(), center = p4)
        } else {
            val start = Offset(w * 0.10f, h * 0.76f)
            val mid = Offset(w * 0.56f, h * 0.36f)
            val end = Offset(w * 0.90f, h * 0.24f)

            val route = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(w * 0.28f, h * 0.76f, w * 0.38f, h * 0.36f, mid.x, mid.y)
                cubicTo(w * 0.72f, h * 0.36f, w * 0.80f, h * 0.54f, end.x, end.y)
            }
            drawPath(
                path = route,
                color = Graphite,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )

            val done = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(w * 0.28f, h * 0.76f, w * 0.38f, h * 0.36f, mid.x, mid.y)
            }
            drawPath(
                path = done,
                color = ElectricLime,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )

            drawCircle(
                color = ElectricLime.copy(alpha = 0.35f),
                radius = 12.dp.toPx() * pulseScale,
                center = mid,
            )
            drawCircle(color = Graphite, radius = 8.dp.toPx(), center = mid)
            drawCircle(color = ElectricLime, radius = 3.5.dp.toPx(), center = mid)
            drawCircle(color = Coral, radius = 6.dp.toPx(), center = end)
        }
    }
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val hasBadge: Boolean = false,
)

@Composable
fun PassengerBottomBar(
    currentRoute: String,
    unreadCount: Int,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        BottomTabItem(RouteSyncRoutes.PASSENGER_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomTabItem(RouteSyncRoutes.LIVE_BUS_TRACKING, "Track", Icons.Filled.LocationOn, Icons.Outlined.LocationOn),
        BottomTabItem(RouteSyncRoutes.ATTENDANCE, "Attendance", Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable),
        BottomTabItem(RouteSyncRoutes.NOTIFICATIONS, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, hasBadge = unreadCount > 0),
        BottomTabItem(RouteSyncRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    )
    RouteSyncBottomBarFrame(tabs = tabs, currentRoute = currentRoute, onNavigate = onNavigate, modifier = modifier)
}

@Composable
fun DriverBottomBar(
    currentRoute: String,
    unreadCount: Int,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        BottomTabItem(RouteSyncRoutes.DRIVER_DASHBOARD, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomTabItem(RouteSyncRoutes.ACTIVE_TRIP, "Active Trip", Icons.Filled.Navigation, Icons.Outlined.Navigation),
        BottomTabItem(RouteSyncRoutes.PASSENGER_LIST_BOARDING, "Passengers", Icons.Filled.Groups, Icons.Outlined.Groups),
        BottomTabItem(RouteSyncRoutes.DRIVER_NOTIFICATIONS, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, hasBadge = unreadCount > 0),
        BottomTabItem(RouteSyncRoutes.DRIVER_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    )
    RouteSyncBottomBarFrame(tabs = tabs, currentRoute = currentRoute, onNavigate = onNavigate, modifier = modifier)
}

@Composable
private fun RouteSyncBottomBarFrame(
    tabs: List<BottomTabItem>,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = PureWhite,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEach { tab ->
                    val selected = tab.route == currentRoute
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Graphite else Color.Transparent)
                            .clickable { onNavigate(tab.route) }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 6.dp)
                            .testTag("nav_${tab.route}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box {
                                Icon(
                                    imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                    contentDescription = tab.label,
                                    tint = if (selected) ElectricLime else OnSurfaceMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                                if (tab.hasBadge && !selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .clip(CircleShape)
                                            .background(Coral),
                                    )
                                }
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                ),
                                color = if (selected) ElectricLime else OnSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandLogoBadge(
    modifier: Modifier = Modifier,
    darkContainer: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (darkContainer) Graphite else ElectricLime),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.DirectionsBus,
            contentDescription = "RouteSync emblem",
            tint = if (darkContainer) ElectricLime else Graphite,
            modifier = Modifier.size(20.dp),
        )
    }
}

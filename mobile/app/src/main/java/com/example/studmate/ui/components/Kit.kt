package com.example.studmate.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.util.initials
import kotlin.math.cos
import kotlin.math.sin

/** 8-point spacing scale. Use these instead of ad-hoc dp values. */
object Space {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
    val screen = 20.dp // horizontal screen gutter
}

// ---------------------------------------------------------------- surfaces

/**
 * Base card: white surface, hairline 6% border, soft shadow tinted with the brand color
 * (never pure grey/black), 24dp corners.
 */
@Composable
fun SmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevated: Boolean = true,
    color: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(Space.m),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    val tint = MaterialTheme.colorScheme.primary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "card-press")
    Column(
        modifier = modifier
            .scale(scale)
            .then(
                if (elevated && !StudMate.colors.dark) Modifier.shadow(16.dp, shape, ambientColor = tint.copy(alpha = 0.10f), spotColor = tint.copy(alpha = 0.10f))
                else Modifier
            )
            .clip(shape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .then(if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

/** A low-emphasis grouped block (sunken background, no shadow) for secondary info. */
@Composable
fun SmInset(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(Space.m),
        content = content,
    )
}

// ---------------------------------------------------------------- buttons

enum class ButtonKind { Primary, Secondary, Ghost, Danger }

/**
 * 52dp tall button. Primary carries a faint white top highlight (inner light) and a violet glow,
 * Secondary is the accent at ~8% with accent text.
 */
@Composable
fun SmButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val (bg, fg) = when (kind) {
        ButtonKind.Primary -> cs.primary to cs.onPrimary
        ButtonKind.Secondary -> cs.primaryContainer to cs.onPrimaryContainer
        ButtonKind.Ghost -> Color.Transparent to cs.primary
        ButtonKind.Danger -> cs.errorContainer to cs.onErrorContainer
    }
    val active = enabled && !loading
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "btn-press")
    Box(
        modifier = modifier
            .scale(scale)
            .then(
                if (kind == ButtonKind.Primary && active && !StudMate.colors.dark)
                    Modifier.shadow(12.dp, shape, ambientColor = cs.primary.copy(alpha = 0.35f), spotColor = cs.primary.copy(alpha = 0.35f))
                else Modifier
            )
            .clip(shape)
            .background(if (active) bg else cs.onSurface.copy(alpha = 0.08f))
            .then(
                if (kind == ButtonKind.Primary && active)
                    Modifier.background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent), endY = 60f))
                else Modifier
            )
            .clickable(enabled = active, interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .heightIn(min = if (compact) 40.dp else 52.dp)
            .padding(horizontal = if (compact) Space.m else Space.l),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = fg, strokeWidth = 2.dp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, null, tint = if (active) fg else cs.onSurface.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Space.xs))
                }
                Text(text, style = MaterialTheme.typography.labelLarge, color = if (active) fg else cs.onSurface.copy(alpha = 0.4f), maxLines = 1)
            }
        }
    }
}

/** Round 44dp icon button on a soft surface (back, close, share…). */
@Composable
fun SmIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.onSurface) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
    }
}

// ---------------------------------------------------------------- inputs

@Composable
fun SmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    supporting: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true,
) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        Spacer(Modifier.height(Space.xs))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder?.let { { Text(it, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)) } },
            leadingIcon = leadingIcon?.let { { Icon(it, null, modifier = Modifier.size(20.dp)) } },
            trailingIcon = trailing,
            supportingText = supporting?.let { { Text(it) } },
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

// ---------------------------------------------------------------- labels & chips

enum class PillTone { Neutral, Accent, Success, Warning, Danger }

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, tone: PillTone = PillTone.Neutral, icon: ImageVector? = null) {
    val cs = MaterialTheme.colorScheme
    val x = StudMate.colors
    val (bg, fg) = when (tone) {
        PillTone.Neutral -> cs.surfaceVariant to cs.onSurface.copy(alpha = 0.72f)
        PillTone.Accent -> cs.primaryContainer to cs.onPrimaryContainer
        PillTone.Success -> x.successContainer to x.success
        PillTone.Warning -> x.warningContainer to x.warning
        PillTone.Danger -> cs.errorContainer to cs.error
    }
    PillRaw(text, bg, fg, modifier, icon)
}

@Composable
fun PillRaw(text: String, container: Color, content: Color, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 10.dp, vertical = Space.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = content, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(Space.xxs))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Selectable chip for filters and multiple choice (tappable selections over typing). */
@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, leading: String? = null) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        shape = CircleShape,
        color = if (selected) cs.primary else cs.surface,
        contentColor = if (selected) cs.onPrimary else cs.onSurface.copy(alpha = 0.8f),
        border = if (selected) null else BorderStroke(1.dp, cs.outline),
    ) {
        Row(Modifier.padding(horizontal = Space.m, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) {
                Text(leading, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------------------------------------------------------------- people

private val avatarPalette = listOf(
    Color(0xFF5B4BFF), Color(0xFF0E9F6E), Color(0xFFE2582B), Color(0xFF2950C9), Color(0xFFB3245F), Color(0xFF0B7A6A),
)

/** Photo when available, otherwise initials on a stable color derived from the name. */
@Composable
fun Avatar(name: String, imageUrl: String?, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val color = avatarPalette[(name.hashCode() and 0x7fffffff) % avatarPalette.size]
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials(name),
            color = color,
            style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
        )
        if (!imageUrl.isNullOrBlank() && (imageUrl.startsWith("http") || imageUrl.startsWith("content"))) {
            AsyncImage(model = imageUrl, contentDescription = name, modifier = Modifier.size(size).clip(CircleShape))
        }
    }
}

// ---------------------------------------------------------------- layout helpers

/** Section header: title on the left, optional text action on the right. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, subtitle: String? = null, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (action != null && onAction != null) {
            Text(
                action,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onAction).padding(horizontal = Space.xs, vertical = Space.xs),
            )
        }
    }
}

/** Screen header with a back button, title, optional subtitle and trailing actions. */
@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)?, modifier: Modifier = Modifier, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = Space.m, vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            SmIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onBack)
            Spacer(Modifier.width(Space.s))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Big tabular value over a small label: the value carries the weight, not the label. */
@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier, valueColor: Color = MaterialTheme.colorScheme.onSurface, icon: ImageVector? = null) {
    Column(modifier) {
        if (icon != null) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(Space.xs))
        }
        Text(value, style = MaterialTheme.typography.titleLarge.merge(Numeric), color = valueColor, maxLines = 1)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

/** Key/value row used in receipts and detail lists. */
@Composable
fun InfoRow(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(600), label = "progress")
    LinearProgressIndicator(
        progress = { animated },
        modifier = modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = color,
        trackColor = color.copy(alpha = 0.12f),
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

// ---------------------------------------------------------------- states

/** Empty states are guidance, not dead ends: emoji, a short why, and the next step. */
@Composable
fun EmptyState(emoji: String, title: String, body: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        modifier.fillMaxWidth().padding(vertical = Space.xl, horizontal = Space.l),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Text(emoji, style = MaterialTheme.typography.displaySmall) }
        Spacer(Modifier.height(Space.m))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Space.xs))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(Space.l))
            SmButton(action, onAction, kind = ButtonKind.Secondary)
        }
    }
}

enum class BannerTone { Info, Success, Error, Offline }

@Composable
fun Banner(text: String, modifier: Modifier = Modifier, tone: BannerTone = BannerTone.Info, action: String? = null, onAction: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    val x = StudMate.colors
    val (bg, fg, icon) = when (tone) {
        BannerTone.Info -> Triple(cs.primaryContainer, cs.onPrimaryContainer, Icons.Rounded.Info)
        BannerTone.Success -> Triple(x.successContainer, x.success, Icons.Rounded.CheckCircle)
        BannerTone.Error -> Triple(cs.errorContainer, cs.onErrorContainer, Icons.Rounded.ErrorOutline)
        BannerTone.Offline -> Triple(x.warningContainer, x.warning, Icons.Rounded.CloudOff)
    }
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(bg).padding(horizontal = Space.m, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Space.s))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = fg, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, style = MaterialTheme.typography.labelLarge, color = fg, modifier = Modifier.clip(CircleShape).clickable(onClick = onAction).padding(Space.xs))
        }
    }
}

/** Auto-dismissing feedback banner bound to a nullable message. */
@Composable
fun FeedbackBanner(message: String?, isError: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(message != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut(), modifier = modifier) {
        Banner(message.orEmpty(), tone = if (isError) BannerTone.Error else BannerTone.Success, action = "Tutup", onAction = onDismiss)
    }
    LaunchedEffect(message) {
        if (message != null && !isError) {
            kotlinx.coroutines.delay(4_000)
            onDismiss()
        }
    }
}

/**
 * The "peak moment" celebration: a check mark that pops in with a spring and a ring of sparkles.
 * Used after enrolling, paying, check-in and earning a certificate.
 */
@Composable
fun Celebration(modifier: Modifier = Modifier, size: Dp = 112.dp, color: Color = StudMate.colors.success) {
    val pop = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) { burst.animateTo(1f, tween(900)) }
    val sparkle = MaterialTheme.colorScheme.primary
    Box(modifier.size(size * 1.6f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size * 1.6f)) {
            val c = center
            val r0 = this.size.minDimension * 0.28f
            val travel = this.size.minDimension * 0.2f * burst.value
            val alpha = (1f - burst.value).coerceIn(0f, 1f)
            for (i in 0 until 10) {
                val angle = Math.toRadians(i * 36.0 - 90.0)
                val r = r0 + travel
                val p = Offset(c.x + (r * cos(angle)).toFloat(), c.y + (r * sin(angle)).toFloat())
                drawCircle(if (i % 2 == 0) sparkle.copy(alpha = alpha) else color.copy(alpha = alpha), radius = if (i % 2 == 0) 6f else 4f, center = p)
            }
            drawCircle(color.copy(alpha = 0.12f * pop.value), radius = r0 * 1.25f * pop.value, center = c)
            drawCircle(color.copy(alpha = 0.25f), radius = r0 * 1.05f * pop.value, center = c, style = Stroke(width = 3f))
        }
        Icon(
            Icons.Rounded.CheckCircle, null, tint = color,
            modifier = Modifier.size(size * 0.62f).scale(pop.value),
        )
    }
}

/** Thin loading bar shown at the top of a screen while the cache refreshes from the server. */
@Composable
fun SyncIndicator(syncing: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(syncing, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = MaterialTheme.colorScheme.primary, trackColor = Color.Transparent)
    }
}

@Composable
fun Dot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(CircleShape).background(color))
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines: Int = Int.MAX_VALUE) {
    Text(text, modifier = modifier, style = MaterialTheme.typography.bodySmall, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

@Composable
fun Strong(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface, maxLines: Int = Int.MAX_VALUE) {
    Text(text, modifier = modifier, style = MaterialTheme.typography.titleMedium, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
}

package dev.daji.designkit.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.BuildConfig
import dev.daji.designkit.R
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkIcon
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors

@Composable
fun AboutScreen() {
    val colors = dkColors()

    DkCard(
        containerColor = colors.primaryContainer,
        contentPadding = PaddingValues(DkSpacing.xl),
    ) {
        DkText(
            text = stringResource(R.string.app_name),
            style = DkTextStyle.Headline,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = DkTextStyle.Caption,
            color = colors.onPrimaryContainer.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        DkText(
            text = stringResource(R.string.about_desc),
            style = DkTextStyle.Body,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DkSpacing.xs),
        ) {
            DkStatusTag(text = "Material 3", color = colors.onPrimaryContainer)
            DkStatusTag(text = "Miuix", color = colors.onPrimaryContainer)
        }
    }

    DkSection(title = stringResource(R.string.section_built_with)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("Jetpack Compose", stringResource(R.string.role_runtime))
            DkDivider()
            TechRow("Material 3 Expressive", stringResource(R.string.role_design_a))
            DkDivider()
            TechRow("Miuix", stringResource(R.string.role_design_b))
            DkDivider()
            TechRow("Material Color Utilities", stringResource(R.string.role_palette))
        }
    }

    DkSection(title = stringResource(R.string.section_license)) {
        DkCard {
            DkText(
                text = stringResource(R.string.license_name),
                style = DkTextStyle.Subtitle,
                color = colors.primary,
            )
            Spacer(modifier = Modifier.height(DkSpacing.xs))
            DkText(
                text = stringResource(R.string.license_body),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
    }

    DkSection(title = stringResource(R.string.section_acknowledgements)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("SukiSU Nova", stringResource(R.string.role_reference))
            DkDivider()
            TechRow("KernelSU", stringResource(R.string.role_lineage))
            DkDivider()
            TechRow("Miuix", stringResource(R.string.role_miuix))
        }
    }
}

@Composable
private fun TechRow(name: String, role: String) {
    DkRow(
        title = name,
        summary = role,
        trailing = {
            DkIcon(
                imageVector = DkIcons.check,
                tint = dkColors().primary,
                modifier = Modifier.size(DkSpacing.lg),
            )
        },
    )
}

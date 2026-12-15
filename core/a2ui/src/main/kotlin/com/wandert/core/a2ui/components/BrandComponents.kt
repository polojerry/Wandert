package com.wandert.core.a2ui.components

import androidx.a2ui.compose.runtime.A2uiComponentScope
import androidx.a2ui.compose.runtime.A2uiComponentState
import androidx.a2ui.compose.ui.A2uiComponent
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wandert.core.designsystem.component.button.AppButton
import com.wandert.core.designsystem.component.button.AppButtonStyle
import com.wandert.core.designsystem.component.card.AppCard

/** Brand Button: same properties and behaviour as the Basic Catalog Button, drawn by [AppButton]. */
object BrandButton : A2uiBasicCatalogV1.Button {
    @Composable
    override fun A2uiComponentScope.TypedContent(
        childId: String,
        variant: A2uiBasicCatalogV1.Button.Variant,
        action: Map<String, Any?>,
        accessibility: A2uiBasicCatalogV1.AccessibilityAttributes?,
        checks: List<A2uiBasicCatalogV1.CheckRule>,
        modifier: Modifier,
    ) {
        val currentAction by rememberUpdatedState(action)
        val onClick: () -> Unit = remember { { dispatchAction(currentAction) } }
        val childState = observeA2uiComponentState(childId)
        val label = accessibility?.label

        // shortcut: a failed check only disables the button, with no error text under it;
        // add the text once a form uses checks.
        AppButton(
            onClick = onClick,
            modifier = if (label == null) {
                modifier
            } else {
                modifier.semantics { contentDescription = label }
            },
            style = when (variant) {
                A2uiBasicCatalogV1.Button.Variant.Primary -> AppButtonStyle.Filled
                A2uiBasicCatalogV1.Button.Variant.Borderless -> AppButtonStyle.Text
                else -> AppButtonStyle.Outlined
            },
            enabled = childState is A2uiComponentState.Success && checks.all { it.condition },
        ) {
            if (childState is A2uiComponentState.Success) {
                A2uiComponent(component = childState.component)
            }
        }
    }
}

/** Brand Card, drawn by [AppCard]. */
object BrandCard : A2uiBasicCatalogV1.Card {
    @Composable
    override fun A2uiComponentScope.TypedContent(
        childId: String,
        accessibility: A2uiBasicCatalogV1.AccessibilityAttributes?,
        modifier: Modifier,
    ) {
        val state = observeA2uiComponentState(childId)
        AppCard(
            modifier = modifier,
            loading = state is A2uiComponentState.Loading,
            errorMessage = (state as? A2uiComponentState.Error)?.let { "${it.exception.message}" },
            // The Material catalog's accessibility modifier is internal, so only the label is passed on.
            contentDescription = accessibility?.label,
        ) {
            if (state is A2uiComponentState.Success) A2uiComponent(component = state.component)
        }
    }
}

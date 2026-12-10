package dev.veroanggra.jancukapp.ui.catalog

import androidx.compose.runtime.Composable
import dev.veroanggra.jancukapp.a2ui.A2UiComponent
import dev.veroanggra.jancukapp.ui.catalog.atoms.ActionTrigger
import dev.veroanggra.jancukapp.ui.catalog.atoms.BrandIconBadge
import dev.veroanggra.jancukapp.ui.catalog.atoms.SemanticPill
import dev.veroanggra.jancukapp.ui.catalog.atoms.StyledText
import dev.veroanggra.jancukapp.ui.catalog.atoms.ThinDivider
import dev.veroanggra.jancukapp.ui.catalog.containers.ColumnGroup
import dev.veroanggra.jancukapp.ui.catalog.containers.RowGroup
import dev.veroanggra.jancukapp.ui.catalog.containers.SurfaceContainer
import dev.veroanggra.jancukapp.ui.catalog.molecules.MetricRow

/**
 * Atomic-design renderer for the agent's generative A2UI trees. Mirrors the
 * brief's NFR-02 guardrail: only these nine primitives exist, so the model
 * can compose freely (per brief_a2ui_atomic_catalog.md section 4's
 * blueprints) without ever escaping brand styling.
 */
object JancukA2UICatalog {

    @Composable
    fun Render(component: A2UiComponent, onShowMessage: (String) -> Unit, onSendQuickPrompt: (String) -> Unit = {}) {
        when (component) {
            is A2UiComponent.SurfaceContainer -> SurfaceContainer(variant = component.variant) {
                RenderChildren(component.children, onShowMessage, onSendQuickPrompt)
            }

            is A2UiComponent.RowGroup -> RowGroup(distribution = component.distribution) {
                RenderChildren(component.children, onShowMessage, onSendQuickPrompt)
            }

            is A2UiComponent.ColumnGroup -> ColumnGroup(gap = component.gap) {
                RenderChildren(component.children, onShowMessage, onSendQuickPrompt)
            }

            is A2UiComponent.StyledText -> StyledText(text = component.text, role = component.role)

            is A2UiComponent.BrandIconBadge -> BrandIconBadge(brandKey = component.brandKey)

            is A2UiComponent.SemanticPill -> SemanticPill(label = component.label, tone = component.tone)

            is A2UiComponent.ActionTrigger -> ActionTrigger(
                label = component.label,
                style = component.style,
                intentAction = component.intentAction,
                payload = component.payload,
                onShowMessage = onShowMessage,
                onSendQuickPrompt = onSendQuickPrompt
            )

            A2UiComponent.ThinDivider -> ThinDivider()

            is A2UiComponent.MetricRow -> MetricRow(label = component.label, value = component.value)
        }
    }

    @Composable
    private fun RenderChildren(children: List<A2UiComponent>, onShowMessage: (String) -> Unit, onSendQuickPrompt: (String) -> Unit) {
        children.forEach { child -> Render(child, onShowMessage, onSendQuickPrompt) }
    }
}

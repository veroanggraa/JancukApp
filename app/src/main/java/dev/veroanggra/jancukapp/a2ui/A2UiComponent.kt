package dev.veroanggra.jancukapp.a2ui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The atomic-design primitives the agent's generative A2UI stream may
 * compose. JancukA2UICatalog renders exactly these nine and nothing else
 * (NFR-02 guardrail) — see brief_a2ui_atomic_catalog.md for the full
 * component catalog and composition blueprints per scenario.
 */
@Serializable
sealed interface A2UiComponent {

    // --- LAYOUT CONTAINERS ---
    @Serializable
    @SerialName("SurfaceContainer")
    data class SurfaceContainer(
        val variant: ContainerVariant = ContainerVariant.OUTLINED,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    @Serializable
    @SerialName("RowGroup")
    data class RowGroup(
        val distribution: RowDistribution = RowDistribution.START,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    @Serializable
    @SerialName("ColumnGroup")
    data class ColumnGroup(
        val gap: GapSize = GapSize.SMALL,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    // --- ATOMS ---
    @Serializable
    @SerialName("StyledText")
    data class StyledText(
        val text: String,
        val role: TextRole = TextRole.BODY
    ) : A2UiComponent

    @Serializable
    @SerialName("BrandIconBadge")
    data class BrandIconBadge(
        val brandKey: String
    ) : A2UiComponent

    @Serializable
    @SerialName("SemanticPill")
    data class SemanticPill(
        val label: String,
        val tone: SemanticTone = SemanticTone.NEUTRAL
    ) : A2UiComponent

    @Serializable
    @SerialName("ActionTrigger")
    data class ActionTrigger(
        val label: String = "",
        val style: TriggerStyle = TriggerStyle.PRIMARY,
        val intentAction: String,
        val payload: Map<String, String> = emptyMap()
    ) : A2UiComponent

    @Serializable
    @SerialName("ThinDivider")
    data object ThinDivider : A2UiComponent

    // --- MOLECULES ---
    @Serializable
    @SerialName("MetricRow")
    data class MetricRow(
        val label: String,
        val value: String
    ) : A2UiComponent
}

@Serializable enum class ContainerVariant { ELEVATED, OUTLINED, SUBTLE }
@Serializable enum class RowDistribution { START, SPACE_BETWEEN }
@Serializable enum class GapSize { SMALL, MEDIUM }
@Serializable enum class TextRole { TITLE, SUBTITLE, PRICE, BODY, CAPTION }
@Serializable enum class SemanticTone { SUCCESS, INFO, WARNING, NEUTRAL }
@Serializable enum class TriggerStyle { PRIMARY, TONAL, ICON }

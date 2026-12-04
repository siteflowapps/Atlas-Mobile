package com.siteflow.atlas.raisepr.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.pill.StatusTone
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.textfield.AtlasDropdownField
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.raisepr.domain.JobTypeOption
import com.siteflow.atlas.raisepr.domain.RaisePrState
import com.siteflow.atlas.raisepr.domain.RaisePrViewModel
import org.koin.compose.koinInject

/**
 * "Raise PR" — a 2-step wizard (Job details → Vendor & locations) that ends in a
 * real `POST /jobs`. Top step indicator, loading submit button, and a success
 * card. All dropdown data is live (see RaisePrViewModel).
 */
@Composable
fun RaisePrScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RaisePrViewModel = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.start() }

    Column(modifier = modifier.fillMaxSize().background(colors.screenBackground)) {
        if (state.createdJobRef == null) {
            BackTopBar(
                title = AppStrings.RAISE_PR_TITLE,
                onBack = { if (state.step == 2) viewModel.goBack() else onBack() },
            )
        }

        when {
            state.createdJobRef != null -> SuccessView(ref = state.createdJobRef!!, onDone = onDone)
            else -> LoadableBox(
                isLoading = state.isLoadingRef,
                error = state.refError,
                hasContent = state.categories.isNotEmpty(),
                onRetry = viewModel::loadReference,
            ) {
                WizardBody(state = state, vm = viewModel)
            }
        }
    }
}

@Composable
private fun WizardBody(state: RaisePrState, vm: RaisePrViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        StepHeader(state)
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppDimens.spaceXl)
                    .padding(top = AppDimens.spaceSm, bottom = AppDimens.spaceXl),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
            ) {
                if (state.step == 1) Step1(state, vm) else Step2(state, vm)
                state.submitError?.let { Text(it, color = MaterialTheme.appColors.error, fontSize = AppDimens.fontMd) }
            }
        }
        ActionBar(state, vm)
    }
}

@Composable
private fun StepHeader(state: RaisePrState) {
    val colors = MaterialTheme.appColors
    Column(modifier = Modifier.padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceMd)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Segmented progress bar
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceXs),
            ) {
                repeat(state.totalSteps) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(AppDimens.barThin)
                            .clip(RoundedCornerShape(AppDimens.radiusXs))
                            .background(if (i < state.step) colors.brandPrimary else colors.divider),
                    )
                }
            }
            Spacer(Modifier.width(AppDimens.spaceLg))
            Text(
                text = "${AppStrings.RAISE_PR_STEP_PREFIX}${state.step}${AppStrings.RAISE_PR_STEP_OF}${state.totalSteps}",
                color = colors.secondaryText,
                fontSize = AppDimens.fontSm,
            )
        }
        Spacer(Modifier.height(AppDimens.spaceLg))
        Text(
            text = if (state.step == 1) AppStrings.RAISE_PR_STEP1_HEAD else AppStrings.RAISE_PR_STEP2_HEAD,
            color = colors.primaryText,
            fontSize = AppDimens.fontH1,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            text = if (state.step == 1) AppStrings.RAISE_PR_STEP1_SUB else AppStrings.RAISE_PR_STEP2_SUB,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
    }
}

@Composable
private fun Step1(state: RaisePrState, vm: RaisePrViewModel) {
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_CATEGORY,
        placeholder = AppStrings.RAISE_PR_SELECT,
        options = state.categories,
        selected = state.categories.firstOrNull { it.id == state.form.categoryId },
        optionLabel = { it.name },
        onSelect = { vm.onCategory(it.id) },
    )
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_BRAND,
        placeholder = if (state.form.categoryId.isBlank()) AppStrings.RAISE_PR_PICK_CATEGORY else AppStrings.RAISE_PR_SELECT,
        options = state.brandsForCategory,
        selected = state.brandsForCategory.firstOrNull { it.id == state.form.brandId },
        optionLabel = { it.name },
        onSelect = { vm.onBrand(it.id) },
        enabled = state.form.categoryId.isNotBlank(),
    )
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_BRAND_MGR,
        placeholder = if (state.form.brandId.isBlank()) AppStrings.RAISE_PR_PICK_BRAND else AppStrings.RAISE_PR_SELECT,
        options = state.brandManagers,
        selected = state.brandManagers.firstOrNull { it.id == state.form.brandManagerId },
        optionLabel = { bm -> bm.name + (bm.budgetTypes.takeIf { it.isNotEmpty() }?.let { " · ${it.joinToString("/")}" } ?: "") },
        onSelect = { vm.onBrandManager(it.id) },
        enabled = state.form.brandId.isNotBlank() && state.brandManagers.isNotEmpty(),
    )
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_ACTIVITY,
        placeholder = AppStrings.RAISE_PR_SELECT,
        options = state.activities,
        selected = state.selectedActivity,
        optionLabel = { it.label },
        onSelect = { vm.onActivity(it.id) },
    )
    state.selectedBudgetType?.let { bt -> BudgetBalanceRow(bt, state.selectedBudgetAvailable) }
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_JOB_TYPE,
        placeholder = AppStrings.RAISE_PR_SELECT,
        options = JobTypeOption.entries,
        selected = state.form.jobType,
        optionLabel = { it.label },
        onSelect = { vm.onJobType(it) },
    )
    AtlasTextField(
        value = state.form.jobName,
        onValueChange = vm::onJobName,
        label = AppStrings.RAISE_PR_JOB_NAME,
        placeholder = AppStrings.RAISE_PR_NAME_HINT,
        modifier = Modifier.fillMaxWidth(),
    )
    AtlasTextField(
        value = state.form.jobDescription,
        onValueChange = vm::onJobDescription,
        label = AppStrings.RAISE_PR_JOB_DESC,
        placeholder = AppStrings.RAISE_PR_DESC_HINT,
        singleLine = false,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Step2(state: RaisePrState, vm: RaisePrViewModel) {
    val colors = MaterialTheme.appColors
    AtlasDropdownField(
        label = AppStrings.RAISE_PR_VENDOR,
        placeholder = if (state.form.categoryId.isBlank()) AppStrings.RAISE_PR_PICK_CATEGORY else AppStrings.RAISE_PR_SELECT,
        options = state.vendorsForCategory,
        selected = state.vendorsForCategory.firstOrNull { it.id == state.form.vendorId },
        optionLabel = { v -> v.name + (v.sapCode?.let { " · $it" } ?: "") },
        onSelect = { vm.onVendor(it.id) },
        enabled = state.form.categoryId.isNotBlank(),
    )
    AtlasTextField(
        value = state.locationQuery,
        onValueChange = vm::onLocationQuery,
        label = AppStrings.RAISE_PR_LOCATIONS,
        placeholder = AppStrings.RAISE_PR_SEARCH_LOC,
        modifier = Modifier.fillMaxWidth(),
    )
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        state.filteredLocations.forEach { loc ->
            val checked = loc.id in state.form.locationIds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.onToggleLocation(loc.id) }
                    .padding(vertical = AppDimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (checked) colors.brandPrimary else colors.secondaryText,
                    modifier = Modifier.size(AppDimens.iconSm),
                )
                Spacer(Modifier.width(AppDimens.spaceMd))
                Text(loc.label, color = colors.primaryText, fontSize = AppDimens.fontLg)
            }
        }
    }
}

@Composable
private fun ActionBar(state: RaisePrState, vm: RaisePrViewModel) {
    val colors = MaterialTheme.appColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardBackground)
            .padding(AppDimens.spaceXl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.step == 1) {
            AtlasButton(
                text = AppStrings.RAISE_PR_NEXT,
                onClick = vm::goNext,
                enabled = state.step1Valid,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            AtlasButton(
                text = if (state.isSubmitting) AppStrings.RAISE_PR_SUBMITTING else AppStrings.RAISE_PR_SUBMIT,
                onClick = vm::submit,
                enabled = state.canSubmit && !state.isSubmitting,
                leadingIcon = if (state.isSubmitting) {
                    {
                        CircularProgressIndicator(
                            modifier = Modifier.size(AppDimens.iconSm),
                            color = colors.primaryText,
                            strokeWidth = 2.dp,
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun BudgetBalanceRow(budgetType: String, available: Long?) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(budgetType + AppStrings.RAISE_PR_BUDGET_SUFFIX, color = colors.secondaryText, fontSize = AppDimens.fontMd)
            Text(
                text = available?.let { CurrencyUtils.formatInr(it) } ?: AppStrings.JOB_DETAIL_DASH,
                color = if ((available ?: 0L) > 0L) colors.success else colors.secondaryText,
                fontSize = AppDimens.fontLg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun SuccessView(ref: String, onDone: () -> Unit) {
    val colors = MaterialTheme.appColors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppDimens.spaceXl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(AppDimens.iconContainerMd)
                .clip(CircleShape)
                .background(colors.success.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(AppDimens.iconLg),
            )
        }

        Spacer(Modifier.height(AppDimens.spaceXl))
        Text(
            text = AppStrings.RAISE_PR_SUCCESS_TITLE,
            color = colors.primaryText,
            fontSize = AppDimens.fontH1,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(Modifier.height(AppDimens.spaceXxl))
        AtlasCard(modifier = Modifier.fillMaxWidth(), accentColor = colors.success) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(ref, color = colors.primaryText, fontSize = AppDimens.font20, fontWeight = FontWeight.SemiBold)
                StatusPill(text = AppStrings.RAISE_PR_SUCCESS_PILL, tone = StatusTone.Success)
            }
            Spacer(Modifier.height(AppDimens.spaceMd))
            Text(AppStrings.RAISE_PR_SUCCESS_MSG, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        }

        Spacer(Modifier.height(AppDimens.spaceXxl))
        AtlasButton(
            text = AppStrings.RAISE_PR_DONE,
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

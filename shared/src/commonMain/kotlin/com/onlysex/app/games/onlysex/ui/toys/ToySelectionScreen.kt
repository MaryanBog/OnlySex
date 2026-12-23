package com.onlysex.app.games.onlysex.ui.toys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.games.onlysex.data.ToyRepository
import com.onlysex.app.core.localization.customAppLocale
import com.onlysex.app.games.onlysex.model.Toy
import com.onlysex.app.games.onlysex.ui.ModuleSelected
import com.onlysex.app.games.onlysex.ui.ModuleSurface
import com.onlysex.app.games.onlysex.ui.ModuleOnAccent
import com.onlysex.app.games.onlysex.ui.ModuleAccent
import com.onlysex.app.games.onlysex.ui.ModuleBackground
import com.onlysex.app.games.onlysex.ui.ModuleSecondary
import com.onlysex.app.games.onlysex.ui.ModuleText
import onlysex.shared.generated.resources.Res
import onlysex.shared.generated.resources.common_back
import onlysex.shared.generated.resources.common_continue_button
import onlysex.shared.generated.resources.onlysex_toy_selection_description
import onlysex.shared.generated.resources.onlysex_toy_selection_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ToySelectionScreen(
    playerCount: Int = 2,
    onContinue: (Set<String>) -> Unit,
    onBack: () -> Unit
) {
    var toys by remember(customAppLocale) {
        mutableStateOf<List<Toy>?>(null)
    }

    LaunchedEffect(customAppLocale) {
        toys = ToyRepository.getToys()
    }

    var selectedToyIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ModuleBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(
                Res.string.onlysex_toy_selection_title
            ),
            color = ModuleText,
            fontSize = 28.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(
                Res.string.onlysex_toy_selection_description
            ),
            modifier = Modifier.padding(
                top = 12.dp,
                bottom = 24.dp
            ),
            color = ModuleSecondary,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        if (toys == null) {
            CircularProgressIndicator(
                color = ModuleAccent
            )

            Spacer(modifier = Modifier.height(24.dp))
        } else {
            toys.orEmpty().filter { playerCount > 1 || it.id != "strap_on" }.forEach { toy ->
                ToyButton(
                    toy = toy,
                    selected = toy.id in selectedToyIds,
                    onClick = {
                        selectedToyIds = if (
                            toy.id in selectedToyIds
                        ) {
                            selectedToyIds - toy.id
                        } else {
                            selectedToyIds + toy.id
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            onClick = {
                onContinue(selectedToyIds)
            },
            enabled = toys != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ModuleAccent,
                contentColor = ModuleOnAccent
            )
        ) {
            Text(
                text = stringResource(
                    Res.string.common_continue_button
                ),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    Res.string.common_back
                ),
                color = ModuleText
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ToyButton(
    toy: Toy,
    selected: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) ModuleAccent else ModuleSurface),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) {
                ModuleSelected
            } else {
                ModuleSurface
            },
            contentColor = ModuleText
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (selected) {
                    "✓ ${toy.name}"
                } else {
                    toy.name
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = toy.description,
                modifier = Modifier.padding(top = 4.dp),
                color = if (selected) {
                    ModuleText
                } else {
                    ModuleSecondary
                },
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
package org.futo.voiceinput.settings.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.voiceinput.R
import org.futo.voiceinput.settings.AZURE_SERVICE_REGION
import org.futo.voiceinput.settings.AZURE_SUBSCRIPTION_KEY
import org.futo.voiceinput.settings.ScreenTitle
import org.futo.voiceinput.settings.ScrollableList
import org.futo.voiceinput.settings.SettingsViewModel
import org.futo.voiceinput.settings.getSettingBlocking
import org.futo.voiceinput.settings.useDataStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzureSettingsEditor() {
    val context = LocalContext.current

    val subscriptionKey = useDataStore(AZURE_SUBSCRIPTION_KEY)
    val serviceRegion = useDataStore(AZURE_SERVICE_REGION)

    val subscriptionKeyValue = remember { mutableStateOf(context.getSettingBlocking(AZURE_SUBSCRIPTION_KEY.key, AZURE_SUBSCRIPTION_KEY.default)) }
    val serviceRegionValue = remember { mutableStateOf(context.getSettingBlocking(AZURE_SERVICE_REGION.key, AZURE_SERVICE_REGION.default)) }

    LaunchedEffect(subscriptionKeyValue.value) {
        subscriptionKey.setValue(subscriptionKeyValue.value)
    }

    LaunchedEffect(serviceRegionValue.value) {
        serviceRegion.setValue(serviceRegionValue.value)
    }

    Column {
        ScreenTitle(title = stringResource(R.string.azure_settings))

        TextField(
            value = subscriptionKeyValue.value,
            onValueChange = {
                subscriptionKeyValue.value = it
            },
            label = { Text(stringResource(R.string.subscription_key)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp, 4.dp)
        )

        TextField(
            value = serviceRegionValue.value,
            onValueChange = {
                serviceRegionValue.value = it
            },
            label = { Text(stringResource(R.string.service_region)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp, 4.dp)
        )
    }
}

@Composable
@Preview
fun ModelsScreen(
    settingsViewModel: SettingsViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    ScrollableList {
        ScreenTitle(stringResource(R.string.model_options), showBack = true, navController = navController)
        AzureSettingsEditor()
    }
}

package necke.justin.android.pokedex.ui

import androidx.compose.material.Button
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import necke.justin.android.pokedex.ActivityLoader
import necke.justin.android.pokedex.Common
import org.json.JSONObject

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DexChooser(activityLoader: ActivityLoader, navController: NavController) {
    val context = LocalContext.current
    var isDropDownOpen by remember { mutableStateOf(false) }
    var selected = "Select one..."

    // Load JSON once
    val genList = remember {
        JSONObject(Common.getRawAsset("dexs/dexs.json", context))
    }

    Button(onClick = { isDropDownOpen = true }) {
        Text("Choose Dex")
    }

    DropdownMenu(
        expanded = isDropDownOpen,
        onDismissRequest = { isDropDownOpen = false }
    ) {

        for (i in 1..genList.length()) {

            val dexList = genList.getJSONArray(i.toString())

            for (j in 0 until dexList.length()) {
                val dex = dexList.getJSONObject(j)

                DexItem(
                    dexName = dex.getString("name"),
                    gen = i,
                    dex = j,
                    activityLoader = activityLoader,
                    onClick = { isDropDownOpen = false }
                )
            }
        }
    }
}

@Composable
fun DexItem(
    dexName: String,
    gen: Int,
    dex: Int,
    activityLoader: ActivityLoader,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        onClick = {
            activityLoader.setDex(gen, dex)
            onClick()
        }
    ) {
        Text(dexName)
    }
}
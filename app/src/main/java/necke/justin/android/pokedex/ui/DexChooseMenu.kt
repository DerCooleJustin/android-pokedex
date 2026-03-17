package necke.justin.android.pokedex.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import necke.justin.android.pokedex.Common
import org.json.JSONObject

@Composable
fun DexChooseMenu(onDismissRequest: () -> Unit, onGameSelect: () -> Unit) {
    val context = LocalContext.current

    // Load JSON once
    val genList = remember {
        JSONObject(Common.getRawAsset("dexs/dexs.json", context))
    }

    Dialog(onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .fillMaxHeight(0.5f)
        ) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column{
                    for (i in 1..genList.length()) {

                        val dexList = genList.getJSONArray(i.toString())

                        for (j in 0 until dexList.length()) {
                            val dex = dexList.getJSONObject(j)

                            DexChooseMenuItem(
                                dexName = dex.getString("name"),
                                gen = i,
                                dex = j,
                                //activityLoader = activityLoader,
                                onClick = onGameSelect
                            )
                        }
                    }
                }
            }
        }
    }

    /*Button(onClick = { isDropDownOpen = true }) {
        androidx.compose.material.Text("Choose Dex")
    }

    androidx.compose.material.DropdownMenu(
        expanded = isDropDownOpen,
        onDismissRequest = { isDropDownOpen = false }
    ) {

        for (i in 1..genList.length()) {

            val dexList = genList.getJSONArray(i.toString())

            for (j in 0 until dexList.length()) {
                val dex = dexList.getJSONObject(j)

                DexChooseMenuItem(
                    dexName = dex.getString("name"),
                    gen = i,
                    dex = j,
                    //activityLoader = activityLoader,
                    onClick = { isDropDownOpen = false }
                )
            }
        }
    }*/
}

@Composable
fun DexChooseMenuItem(
    dexName: String,
    gen: Int,
    dex: Int,
    //activityLoader: ActivityLoader,
    onClick: () -> Unit
) {
    Text(text = dexName, modifier = Modifier.clickable(enabled = true, onClick = onClick))
}
//endregion

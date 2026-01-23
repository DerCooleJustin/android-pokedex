package necke.justin.android.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import necke.justin.android.pokedex.ui.DexOverview
import necke.justin.android.pokedex.ui.theme.PokédexTheme
import org.json.JSONObject

lateinit var typeData: JSONObject

class ActivityLoader : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PokedexDataStore.init(this)
        setContent {
            PokédexTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = colorScheme.background) {
                    DexOverview()
                }
            }
        }
    }
}
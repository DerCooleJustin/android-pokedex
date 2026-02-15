package necke.justin.android.pokedex.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import necke.justin.android.pokedex.Common
import org.json.JSONObject

@Composable
@Preview
fun DetailView(monNationalNumber: Int = 25) {
    val context = LocalContext.current
    val locale = Locale.current.language

    val monAsyncPainter: AsyncImagePainter = rememberAsyncImagePainter(
        model = "file:///android_asset/monImages/${monNationalNumber}.webp"
    )
    val monData: JSONObject = remember { JSONObject(Common.getRawAsset("monData/$monNationalNumber.json", context)) }

    val name: String = Common.getLocalMonName(monData, locale)

    Column(Modifier.fillMaxSize().systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally){
        Text(text = name, fontSize = 50.sp, fontWeight = FontWeight.Bold)
        Image(monAsyncPainter, null)


    }
}
package com.wizlabs.gpscamera

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** A live Wiz Labs app (house link, not an ad). GPS Camera itself is never listed. */
data class WizApp(val pkg: String, val name: String, @StringRes val line: Int, @DrawableRes val icon: Int)

/** The Wiz Labs apps shown in Settings. Own packages only; keep in step with WIZAPPS_PUBLISHED.md. */
object WizFamily {
    val apps = listOf(
        WizApp("com.wizlabs.photofit", "Wiz Photo Fit", R.string.fam_photofit, R.drawable.family_photofit),
        WizApp("com.wizlabs.pdfmaster", "Wiz PDF Master", R.string.fam_pdf, R.drawable.family_pdf),
        WizApp("com.wizlabs.billbox", "Wiz Bill Box", R.string.fam_bill, R.drawable.family_bill),
        WizApp("com.wizlabs.wizdipcharts", "Wiz Dip Charts", R.string.fam_dip, R.drawable.family_dip),
        WizApp("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel),
    )

    fun marketUri(pkg: String) = "market://details?id=$pkg"
    fun webUri(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    /** Opens the app's Play page: the Play app first, the browser if there is none. */
    fun open(ctx: Context, pkg: String) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(marketUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
}

/** The list inside the "More Wiz apps" settings card: icon, name, one line; a tap opens Play. */
@Composable
fun MoreWizAppsList() {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth()) {
        for ((i, a) in WizFamily.apps.withIndex()) {
            if (i > 0) CardDivider()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { WizFamily.open(ctx, a.pkg) }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(a.icon), contentDescription = null,
                    Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, GpsLine, RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.name, color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(a.line), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

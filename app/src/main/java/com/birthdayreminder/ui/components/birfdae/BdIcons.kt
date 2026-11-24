package com.birthdayreminder.ui.components.birfdae

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.birthdayreminder.R

/**
 * The interface icon set.
 *
 * Every glyph is a stroked 24 × 24 vector drawn in white and tinted at the
 * call site, so one resource serves every colour and size. Strokes are in
 * viewBox units and therefore scale with the rendered size, which is what the
 * prototype does.
 *
 * @property res the vector resource
 */
enum class BdIcon(
    @DrawableRes val res: Int,
) {
    Birthday(R.drawable.ic_birthday),
    Calendar(R.drawable.ic_calendar),
    Settings(R.drawable.ic_settings),
    Back(R.drawable.ic_chevron_left),
    ChevronRight(R.drawable.ic_chevron_right),
    ChevronLeft(R.drawable.ic_chevron_left),
    Bell(R.drawable.ic_bell),
    Close(R.drawable.ic_close),
    Check(R.drawable.ic_check),
    Edit(R.drawable.ic_edit),
    Plus(R.drawable.ic_plus),
    Camera(R.drawable.ic_camera),
    Clock(R.drawable.ic_clock),
    Info(R.drawable.ic_info),
    Search(R.drawable.ic_search),
    Person(R.drawable.ic_person),
    Shield(R.drawable.ic_shield),
    Download(R.drawable.ic_download),
    Droplet(R.drawable.ic_droplet),
    Alert(R.drawable.ic_alert),
    Refresh(R.drawable.ic_refresh),
    More(R.drawable.ic_more),
}

/**
 * Draws one [BdIcon] at [size] in [tint].
 *
 * @param icon the glyph
 * @param size the square rendered size
 * @param tint the stroke colour
 * @param modifier applied to the icon
 * @param contentDescription spoken description, or null when a labelled parent
 *   already carries the meaning
 */
@Composable
fun BdIconView(
    icon: BdIcon,
    size: Dp,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Icon(
        painter = painterResource(icon.res),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
    )
}

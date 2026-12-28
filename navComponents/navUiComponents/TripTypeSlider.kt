package optimologic.driver.navComponents.navUiComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import optimologic.driver.core.domain.models.appHelpModels.TripType
import optimologic.driver.core.ui.components.invisibleClickable
import optimologic.driver.core.ui.definedAppConstants.CornerMeasure
import optimologic.driver.core.ui.definedAppConstants.Measure
import optimologic.driver.core.ui.definedAppConstants.TextSize
import optimologic.driver.core.ui.definedAppConstants.colors
import optimologic.driver.core.ui.definedAppConstants.dp
import optimologic.driver.core.ui.definedAppConstants.sp

@Composable
fun TripTypeSlider(viewModel: SideBarViewModel = hiltViewModel()) {
    val chosenTripType by viewModel.tripTypeShown

    Column(
        modifier =
            Modifier
                .padding(horizontal = Measure.S150.dp)
                .border(
                    Measure.S10.dp,
                    if (chosenTripType == TripType.TRIP) MaterialTheme.colors.mainGreen else MaterialTheme.colors.mainBlue,
                    RoundedCornerShape(CornerMeasure.S200.dp),
                ).padding(vertical = Measure.S100.dp, horizontal = Measure.S100.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .background(
                        color = MaterialTheme.colors.background,
                        shape = RoundedCornerShape(CornerMeasure.S200.dp),
                    ).invisibleClickable {
                        viewModel.toggleTripTypeButton()
                    },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        // .padding(top = Measure.S50.dp, start = Measure.S50.dp, end = Measure.S50.dp)
                        .background(
                            color =
                                if (chosenTripType == TripType.TRIP) {
                                    MaterialTheme.colors.mainGreen
                                } else {
                                    Color.Transparent
                                },
                            shape = RoundedCornerShape(Measure.S100.dp),
                        ).padding(vertical = Measure.S100.dp),
            ) {
                Text(
                    "Trips",
                    color =
                        if (chosenTripType == TripType.TRIP) {
                            MaterialTheme.colors.textWhite
                        } else {
                            MaterialTheme.colors.textPrimary
                        },
                    fontSize = TextSize.S250.sp, // modifier = Modifier.padding(horizontal = 5.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        // .padding(bottom = Measure.S50.dp, start = Measure.S50.dp, end = Measure.S50.dp)
                        .background(
                            color =
                                if (chosenTripType == TripType.LOCAL_TRIP) {
                                    MaterialTheme.colors.mainBlue
                                } else {
                                    Color.Transparent
                                },
                            shape = RoundedCornerShape(Measure.S100.dp),
                        ).padding(vertical = Measure.S100.dp),
            ) {
                Text(
                    text = "Local Trip",
                    color =
                        if (chosenTripType == TripType.LOCAL_TRIP) {
                            MaterialTheme.colors.textWhite
                        } else {
                            MaterialTheme.colors.textPrimary
                        },
                    fontSize = TextSize.S250.sp,
                    modifier = Modifier.padding(horizontal = Measure.S50.dp),
                )
            }
        }
    }
}
//
// @Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_UNDEFINED, showBackground = true)
// @Preview(name = "Full Preview", showSystemUi = true)
// @Composable
// fun Preview() {
//    Box(Modifier.fillMaxSize().background(color = Color.Magenta)) {
//        DeliveryTypeSelector()
//    }
// }

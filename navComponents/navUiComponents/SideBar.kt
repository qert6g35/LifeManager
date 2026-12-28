package optimologic.driver.navComponents.navUiComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import optimologic.driver.R
import optimologic.driver.core.ui.components.LogoView
import optimologic.driver.core.ui.components.SidebarButton
import optimologic.driver.core.ui.definedAppConstants.Measure
import optimologic.driver.core.ui.definedAppConstants.colors
import optimologic.driver.core.ui.definedAppConstants.dp
import optimologic.driver.core.ui.R as uiR

@Composable
fun SideBar(viewModel: SideBarViewModel = hiltViewModel()) {
    Column(
        Modifier
            .width(Measure.S2500.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colors.background)
            .padding(top = Measure.S600.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LogoView(width = Measure.S1500.dp, height = Measure.S300.dp)

        Spacer(Modifier.height(Measure.S500.dp))

        Spacer(Modifier.height(Measure.S200.dp))

        // SectionSwitcher
        TripTypeSlider()

        Spacer(Modifier.height(Measure.S500.dp))

        Column(verticalArrangement = Arrangement.spacedBy(Measure.S100.dp)) {
            SidebarButton(
                icon = {
                    Icon(
                        Icons.Default.Archive,
                        contentDescription = "Archive",
                        tint = MaterialTheme.colors.textPrimary,
                    )
                },
                text = stringResource(R.string.SideBar_archivalTab),
                onClick = {
                    viewModel.archivalTrips()
                },
            )

            SidebarButton(
                icon = {
                    Icon(
                        ImageVector.vectorResource(uiR.drawable.info_icon),
                        contentDescription = "Archive",
                        tint = MaterialTheme.colors.textPrimary,
                    )
                },
                text = stringResource(R.string.SideBar_aboutTab),
                onClick = {
                    viewModel.about()
                },
            )

            SidebarButton(
                icon = {
                    Icon(
                        Icons.Default.BugReport,
                        contentDescription = "SendLogs",
                        tint = MaterialTheme.colors.textError,
                    )
                },
                text = stringResource(R.string.SideBar_sendLogs),
                onClick = {
                    viewModel.sendLog()
                },
            )

            SidebarButton(
                icon = {
                    Icon(
                        rememberVectorPainter(ImageVector.vectorResource(uiR.drawable.log_out)),
                        contentDescription = "Log Out icon",
                        tint = MaterialTheme.colors.textPrimary,
                    )
                },
                text = stringResource(R.string.SideBar_logOut),
                onClick = {
                    viewModel.showLogOutDialog()
                },
            )
        }
    }
}

// @Composable
// private fun SectionSwitcher(
//    tripsAreActive: Boolean,
//    onClick: () -> Unit,
// ) {
//    val shape = RoundedCornerShape(Measure.S100.dp)
//    Box(
//        Modifier
//            .height(Measure.S1300.dp)
//            .padding(horizontal = Measure.S250.dp)
//            .background(Color.Transparent)
//            .border(1.dp, MaterialTheme.colors.appThemeGreen, shape)
//            .invisibleClickable(onClick)
//            .padding(Measure.S100.dp),
//    ) {
//        Column {
//            Box(Modifier.fillMaxHeight(CornerMeasure.P50.percentage(1f))) {
//            }
//            Box(Modifier.fillMaxHeight()) {
//            }
//        }
//    }
// }

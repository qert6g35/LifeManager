package optimologic.driver.navComponents.navUiComponents

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import optimologic.driver.R
import optimologic.driver.core.ui.components.invisibleClickable
import optimologic.driver.core.ui.definedAppConstants.Measure
import optimologic.driver.core.ui.definedAppConstants.TextSize
import optimologic.driver.core.ui.definedAppConstants.TextStyle
import optimologic.driver.core.ui.definedAppConstants.colors
import optimologic.driver.core.ui.definedAppConstants.dp
import optimologic.driver.core.ui.definedAppConstants.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(viewModel: TopBarViewModel = hiltViewModel()) {
    val showTopBar by viewModel.showTopBar.collectAsState()
    val showBackInTopBar by viewModel.showBackButtonInTopAppBar.collectAsState()
    val actionIcon = if (showBackInTopBar) R.drawable.back else R.drawable.burger_menu
    val logoIcon =
        if (isSystemInDarkTheme()) {
            R.drawable.logo_white
        } else {
            R.drawable.logo_green
        }

    val user by viewModel.user.collectAsState()
    if (showTopBar) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    user?.firstAndLastName ?: stringResource(R.string.TopBar_defaultDriverName),
                    style =
                        TextStyle.Title.style.copy(
                            fontSize = TextSize.S250.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colors.textTopBar,
                        ),
                )
            },
            navigationIcon = {
                Row(modifier = Modifier.wrapContentSize().clip(RectangleShape)) {
                    Spacer(Modifier.width(Measure.S300.dp))
                    if (showBackInTopBar) {
                        Icon(
                            painter = painterResource(id = actionIcon),
                            contentDescription = stringResource(R.string.TopBar_backactionIconDescription),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(Measure.S300.dp).invisibleClickable(onClick = { viewModel.topBarNavigationAction() }),
                        )
                    } else {
                        Icon(
                            imageVector = ImageVector.vectorResource(actionIcon),
                            contentDescription = stringResource(R.string.TopBar_menuActionIcon),
                            tint = MaterialTheme.colors.textTopBar,
                            modifier = Modifier.invisibleClickable(onClick = { viewModel.topBarNavigationAction() }),
                        )
                    }
                }
            },
            actions = {
                Icon(
                    imageVector = ImageVector.vectorResource(logoIcon),
                    contentDescription = stringResource(R.string.TopBar_logoDescription),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(Measure.S300.dp),
                )
                Spacer(Modifier.width(Measure.S300.dp))
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colors.background,
                ),
            // actions,
            // expandedHeight ,
            // windowInsets ,
            // colors ,
            // scrollBehavior
        )
    }
}

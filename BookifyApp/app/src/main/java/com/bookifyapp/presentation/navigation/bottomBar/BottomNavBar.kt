package com.bookifyapp.presentation.navigation.bottomBar

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset


@Composable
fun BottomNavBar(navController: NavHostController) {
    val screens = listOf(
        BottomBarItem.Home,
        BottomBarItem.Profile,
        BottomBarItem.Groups,
        BottomBarItem.Settings,
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomBarDestination = screens.any { it.route == currentDestination?.route }

    val colors = MaterialTheme.colorScheme

    if (bottomBarDestination) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .drawBehind {
                    val borderSize = .5.dp.toPx()

                    drawLine(
                        color = colors.onPrimary.copy(alpha = 0.3f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),

                        strokeWidth = borderSize
                    )
                },
            contentAlignment = Alignment.BottomCenter
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface // crem
                )
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp
                ) {
                    screens.forEach { screen ->
                        AddItem(
                            screen = screen,
                            currentDestination = currentDestination,
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.AddItem(
    screen: BottomBarItem,
    currentDestination: NavDestination?,
    navController: NavHostController
) {
    val isSelected = currentDestination?.hierarchy?.any {
        it.route == screen.route
    } == true

    val colors = MaterialTheme.colorScheme

    NavigationBarItem(
        selected = isSelected,
        onClick = {
            navController.navigate(screen.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        },

        colors = NavigationBarItemDefaults.colors(
            indicatorColor = Color.Transparent,

            selectedIconColor = colors.onPrimary,
            selectedTextColor = colors.onPrimary,

            unselectedIconColor = Color.DarkGray.copy(alpha = 0.7f),
            unselectedTextColor = Color.DarkGray.copy(alpha = 0.7f)
        ),

        icon = {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = 10.dp)
                    .height(40.dp)
                    .indication(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    )

                    .let {
                        if (isSelected) {
                            it
                                .background(
                                    color = colors.onPrimary.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        } else {
                            it.padding(0.dp)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = screen.title,
                    modifier = Modifier.size(22.dp),
                    tint = if (isSelected)
                        colors.onPrimary
                    else
                        Color.DarkGray.copy(alpha = 0.7f)
                )
            }
        }
        ,

        label = {
            Text(
                text = screen.title,
                color = if (isSelected)
                    colors.onPrimary
                else
                    Color.DarkGray.copy(alpha = 0.7f)
            )
        }
    )
}
package com.example.whatsappclone.presentation.bottomnavigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.whatsappclone.R

@Composable
@Preview(showSystemUi = true)
fun BottomNavigation() {
    BottomAppBar(
        tonalElevation = 12.dp,
        containerColor = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listItem.forEach { item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = item.image),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(item.title, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class BottomBarIcons(
    val image: Int,
    val title: String
)

val listItem = listOf(
    BottomBarIcons(
        image = R.drawable.chat_icon,
        title = "Chats"
    ),
    BottomBarIcons(
        image = R.drawable.update_icon,
        title = "Updates"
    ),
    BottomBarIcons(
        image = R.drawable.communities_icon,
        title = "Communities"
    ),
    BottomBarIcons(
        image = R.drawable.telephone,
        title = "Call"
    )
)





























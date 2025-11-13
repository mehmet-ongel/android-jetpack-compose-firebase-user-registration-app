package com.oakacademy.firebasewithcompose.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SwipeToDismissContainer(
    onDismiss:()-> Unit,
    content: @Composable ()-> Unit
){

    val dismissState = rememberSwipeToDismissBoxState(

        initialValue = SwipeToDismissBoxValue.Settled,
        confirmValueChange = { dismissValue ->

            if (dismissValue == SwipeToDismissBoxValue.StartToEnd || dismissValue == SwipeToDismissBoxValue.EndToStart){

                onDismiss()
                true

            }else{
                false
            }

        },
        positionalThreshold = {it*0.5F}

    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {

            val horizontalArrangementOfTrashIcon = if (
                dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            ){
                Arrangement.Start
            }else{
                Arrangement.End
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Red)
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = horizontalArrangementOfTrashIcon
            ) {

                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete User",
                    tint = Color.White
                )

            }

        },
        modifier = Modifier
            .padding(top = 3.dp, start = 3.dp, end = 3.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        content()
    }

}

















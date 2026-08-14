package com.example.alphanotes.screens

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavHostController
import com.example.alphanotes.models.AlphaNote
import com.example.alphanotes.navigation.NavScreensRoute
import com.example.alphanotes.ui.theme.colorBlack
import com.example.alphanotes.ui.theme.colorGrey
import com.example.alphanotes.ui.theme.colorRed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore


@Composable
fun NoteScreen(navHostController: NavHostController) {

    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val firebaseDb = FirebaseFirestore.getInstance()
    val notesDbRef = firebaseDb.collection("alphaNotes")

    val notesList = remember {
        mutableStateListOf<AlphaNote>()
    }

    val dataValue = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        notesDbRef.whereEqualTo("userId", currentUserId).addSnapshotListener { value, error ->
            if (error == null && value != null) {
                val data = value.documents.mapNotNull { doc ->
                    doc.toObject(AlphaNote::class.java)?.copy(id = doc.id)
                }
                notesList.clear()
                notesList.addAll(data)
                dataValue.value = true
            } else {
                dataValue.value = false
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                contentColor = White,
                containerColor = colorRed,
                shape = RoundedCornerShape(corner = CornerSize(100.dp)),
                onClick = {
                    navHostController.navigate(NavScreensRoute.InsertData.route+"/defaultId")
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Note"
                )
            }
        }
    ) {innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(colorBlack)
                .fillMaxSize()
        ) {

            Column(modifier = Modifier.padding(15.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Notes Icon",
                            tint = White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AlphaNotes Cluster",
                            style = TextStyle(fontSize = 20.sp),
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(text = "Sign Out",color = White, fontSize = 20.sp)
//                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(

                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = White,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable {
                                auth.signOut()
                                navHostController.navigate(NavScreensRoute.LoginScreen.route) {
                                    popUpTo(NavScreensRoute.NoteScreen.route) { inclusive = true }
                                }
                            }
                    )
                }

                if(dataValue.value){
                    LazyColumn {
                        items(notesList){notes ->
                            ListItems(notes,notesDbRef, navHostController)
                        }
                    }

                }else{
                    Box(modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(25.dp).align(Alignment.Center)
                        )
                    }
                }

            }
        }

    }
}


@Composable
fun ListItems(
    notes: AlphaNote,
    notesDbRef: CollectionReference,
    navHostController: NavHostController
) {

    val context = LocalContext.current

    var expanded by remember {mutableStateOf(false)}
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .clip(shape = RoundedCornerShape(corner = CornerSize(20.dp)))
            .background(colorGrey)
            .clickable {
                navHostController.navigate(NavScreensRoute.InsertData.route + "/${notes.id}")
            }

    ) {

        DropdownMenu(modifier = Modifier.background(White),
            properties = PopupProperties(clippingEnabled = true),
            offset = DpOffset(x = (-40).dp,y = 0.dp),
            expanded = expanded,
            onDismissRequest = {expanded = false}
        ) {
            DropdownMenuItem(
                text = {Text(text = "Edit", style = TextStyle(color = colorGrey))},
                onClick = {
                    navHostController.navigate(NavScreensRoute.InsertData.route+"/${notes.id}")
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text(text = "Delete", style = TextStyle(color = colorGrey)) },
                onClick = {
                    expanded = false
                    val alertDialog = AlertDialog.Builder(context)
                    alertDialog.setMessage("Are you sure to delete this AlphaNote?")
                    alertDialog.setPositiveButton("Yes") { dialog, which ->
                        dialog?.dismiss()
                        notesDbRef.document(notes.id).delete()
                            .addOnSuccessListener {
                                Toast.makeText(context, "Note Deleted", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Failed to delete note", Toast.LENGTH_SHORT).show()
                            }
                    }

                    alertDialog.setNegativeButton("No") { dialog, which ->
                        dialog?.dismiss()
                    }

                    alertDialog.show()
                }
            )
        }

        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "More",
            tint = White,
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                .clickable {
                    expanded = true
                }
        )
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = notes.title, color = White)
            Text(text = notes.description, color = White)
        }
    }
}
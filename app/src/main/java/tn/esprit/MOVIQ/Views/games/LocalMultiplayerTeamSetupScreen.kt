package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel
import tn.esprit.MOVIQ.viewmodels.games.PlayerGroup

@Composable
fun LocalMultiplayerTeamSetupScreen(
    vm: LocalMultiplayerViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var groupNameInput by remember { mutableStateOf("") }
    var memberNameInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        Color(0xFF3B0045),
                        Color(0xFF4A0082)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ChevronLeft, "Back", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text("Local Multiplayer", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Instructions
            if (vm.currentEditingGroup == null) {
                Text(
                    "Create groups (minimum 2, maximum 4)",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp).background(vm.currentEditingGroup!!.color, CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Adding members to ${vm.currentEditingGroup!!.name}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    "Add 1-4 members, then tap Done",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Input Area
            if (vm.currentEditingGroup == null) {
                // Group Name Input
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = groupNameInput,
                        onValueChange = { groupNameInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = { Text("Group name (e.g., Team Alpha)", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (vm.createGroup(groupNameInput)) groupNameInput = ""
                        })
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(
                        onClick = { if (vm.createGroup(groupNameInput)) groupNameInput = "" },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFB86BFF), CircleShape)
                    ) {
                        Icon(Icons.Default.Add, "Add Group", tint = Color.White)
                    }
                }
            } else {
                // Member Name Input
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = memberNameInput,
                        onValueChange = { memberNameInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .border(2.dp, vm.currentEditingGroup!!.color.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = { Text("Member name", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            vm.addMemberToCurrentGroup(memberNameInput)
                            if (vm.groupError == null) memberNameInput = ""
                        })
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(
                        onClick = {
                            vm.addMemberToCurrentGroup(memberNameInput)
                            if (vm.groupError == null) memberNameInput = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(vm.currentEditingGroup!!.color, CircleShape)
                    ) {
                        Icon(Icons.Default.Add, "Add Member", tint = Color.White)
                    }
                }

                // Current Members List (Mini)
                if (vm.currentEditingGroup!!.members.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                        Text(
                            "Members (${vm.currentEditingGroup!!.members.size}/4)",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        vm.currentEditingGroup!!.members.forEach { member ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                Box(modifier = Modifier.size(8.dp).background(vm.currentEditingGroup!!.color, CircleShape))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(member, color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }

                // Done / Cancel Buttons
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            vm.cancelEditingGroup()
                            groupNameInput = ""
                            memberNameInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.8f))
                    }
                    Button(
                        onClick = {
                            vm.finishEditingGroup()
                            if (vm.currentEditingGroup == null) {
                                groupNameInput = ""
                                memberNameInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (vm.currentEditingGroup!!.members.isNotEmpty())
                                vm.currentEditingGroup!!.color else Color.White.copy(alpha = 0.2f)
                        ),
                        enabled = vm.currentEditingGroup!!.members.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Done", color = Color.White)
                    }
                }
            }

            // Error Display
            vm.groupError?.let { error ->
                Text(
                    text = error,
                    color = Color(0xFFFFB5AB),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Groups List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(vm.groups) { index, group ->
                    ColoredGroupTeamRow(index = index, group = group, onRemove = { vm.removeGroup(group) })
                }
            }

            // Continue Button
            if (vm.currentEditingGroup == null) {
                Button(
                    onClick = onNext,
                    enabled = vm.groups.size >= 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (vm.groups.size >= 2) Color(0xFFB86BFF) else Color.White.copy(alpha = 0.2f)
                    )
                ) {
                    Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ColoredGroupTeamRow(index: Int, group: PlayerGroup, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
            .border(1.dp, group.color.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp).background(group.color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("${index + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(group.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = group.color, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    group.members.joinToString(", "),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, "Remove", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
        }
    }
}

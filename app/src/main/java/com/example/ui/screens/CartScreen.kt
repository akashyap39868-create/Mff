package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FoodViewModel
import com.example.ui.components.VegBadge
import com.example.ui.theme.FoodPrimary
import com.example.ui.theme.FoodSecondary
import com.example.ui.theme.FoodVegGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: FoodViewModel,
    onBack: () -> Unit,
    onOrderPlaced: (String) -> Unit
) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    val appliedDiscount by viewModel.appliedDiscount.collectAsState()
    val appliedPromoName by viewModel.appliedPromoName.collectAsState()

    val customerName by viewModel.customerName.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val deliveryAddress by viewModel.deliveryAddress.collectAsState()
    val deliveryLandmark by viewModel.deliveryLandmark.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()

    var promoInput by remember { mutableStateOf("") }
    var promoMessage by remember { mutableStateOf<String?>(null) }

    val itemTotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = if (itemTotal >= 200.0) 0.0 else 25.0
    val packagingFee = if (cartItems.isNotEmpty()) 15.0 else 0.0
    val finalTotal = (itemTotal + deliveryFee + packagingFee - appliedDiscount).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Checkout & Home Delivery",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Zaika Fast Food Shop",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FoodPrimary),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = "Empty Cart",
                        modifier = Modifier.size(72.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Cart is Empty!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add tasty fast food, Indian dishes, or Chinese items from our menu to place an order.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = FoodPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("EXPLORE MENU NOW", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cart Items List
                item {
                    Text(
                        text = "Your Order Summary (${cartItems.sumOf { it.quantity }} Items)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(cartItems, key = { it.itemId }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_item_${item.itemId}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    VegBadge(isVeg = item.isVeg, size = 14.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = item.hindiName,
                                    fontSize = 11.sp,
                                    color = FoodPrimary
                                )
                                Text(
                                    text = "₹${item.price.toInt()} each",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.border(
                                        1.dp,
                                        Color.LightGray,
                                        RoundedCornerShape(8.dp)
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                viewModel.updateCartQuantity(
                                                    item.itemId,
                                                    item.quantity - 1
                                                )
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Remove,
                                                contentDescription = "Dec",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }

                                        Text(
                                            text = "${item.quantity}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                viewModel.updateCartQuantity(
                                                    item.itemId,
                                                    item.quantity + 1
                                                )
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Inc",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = "₹${(item.price * item.quantity).toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Delivery Address & Contact Details Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = "Delivery Address",
                                    tint = FoodPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Home Delivery Address",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { viewModel.customerName.value = it },
                                label = { Text("Your Full Name") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("customer_name_input"),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customerPhone,
                                onValueChange = { viewModel.customerPhone.value = it },
                                label = { Text("Mobile Phone Number (+91)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("customer_phone_input"),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = deliveryAddress,
                                onValueChange = { viewModel.deliveryAddress.value = it },
                                label = { Text("Full Home Delivery Address") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delivery_address_input")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = deliveryLandmark,
                                onValueChange = { viewModel.deliveryLandmark.value = it },
                                label = { Text("Landmark / Nearby Spot") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delivery_landmark_input"),
                                singleLine = true
                            )
                        }
                    }
                }

                // Promo Coupon Code Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocalOffer,
                                    contentDescription = "Coupon",
                                    tint = FoodSecondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Apply Promo Coupon",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = promoInput,
                                    onValueChange = { promoInput = it },
                                    placeholder = { Text("Enter ZAIKA50") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (promoInput.isNotBlank()) {
                                            promoMessage = viewModel.applyPromoCode(promoInput)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = FoodPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("apply_promo_btn")
                                ) {
                                    Text("APPLY")
                                }
                            }

                            if (appliedPromoName != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Applied: ${appliedPromoName}",
                                    color = FoodVegGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            } else if (promoMessage != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = promoMessage!!,
                                    color = if (promoMessage!!.startsWith("Success")) FoodVegGreen else Color.Red,
                                    fontSize = 12.sp
                                )
                            }

                            // Coupon shortcuts
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FoodSecondary.copy(alpha = 0.2f),
                                    modifier = Modifier.clickable {
                                        promoInput = "ZAIKA50"
                                        promoMessage = viewModel.applyPromoCode("ZAIKA50")
                                    }
                                ) {
                                    Text(
                                        text = "🏷️ ZAIKA50 (₹50 OFF)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        )
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FoodSecondary.copy(alpha = 0.2f),
                                    modifier = Modifier.clickable {
                                        promoInput = "TASTY20"
                                        promoMessage = viewModel.applyPromoCode("TASTY20")
                                    }
                                ) {
                                    Text(
                                        text = "🏷️ TASTY20 (₹40 OFF)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment Mode Selection Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Payment,
                                    contentDescription = "Payment Mode",
                                    tint = FoodPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Select Payment Mode",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            val paymentOptions = listOf(
                                "Cash on Delivery (COD)",
                                "UPI (Google Pay / PhonePe / Paytm)",
                                "Debit / Credit Card"
                            )

                            paymentOptions.forEach { option ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectedPaymentMethod.value = option }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = (selectedPaymentMethod == option),
                                        onClick = { viewModel.selectedPaymentMethod.value = option },
                                        colors = RadioButtonDefaults.colors(selectedColor = FoodPrimary)
                                    )
                                    Text(
                                        text = option,
                                        fontSize = 13.sp,
                                        fontWeight = if (selectedPaymentMethod == option) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Bill Details Breakdown Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Bill Details",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            BillRow("Item Subtotal", "₹${itemTotal.toInt()}")

                            val delText = if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}"
                            BillRow("Home Delivery Fee", delText, isHighlight = deliveryFee == 0.0)

                            BillRow("Packaging & Govt Taxes", "₹${packagingFee.toInt()}")

                            if (appliedDiscount > 0) {
                                BillRow("Promo Discount", "-₹${appliedDiscount.toInt()}", isDiscount = true)
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "To Pay Total",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "₹${finalTotal.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FoodPrimary
                                )
                            }
                        }
                    }
                }

                // Place Order Button
                item {
                    Button(
                        onClick = {
                            if (deliveryAddress.isBlank() || customerPhone.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Please fill delivery address and phone number",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                viewModel.placeOrder { newOrderId ->
                                    Toast.makeText(
                                        context,
                                        "🎉 Order Placed Successfully! Home Delivery dispatched.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    onOrderPlaced(newOrderId)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_place_order_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = FoodPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.DirectionsBike,
                                contentDescription = "Bike",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CONFIRM & PLACE ORDER (₹${finalTotal.toInt()})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun BillRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = Color.Gray)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = when {
                isDiscount -> FoodVegGreen
                isHighlight -> FoodVegGreen
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

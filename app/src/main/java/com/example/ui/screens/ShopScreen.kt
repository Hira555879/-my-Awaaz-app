package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.CampusShop
import com.example.data.CampusShopCatalog
import com.example.data.OrderFulfillmentType
import com.example.data.ShopCategory
import com.example.data.ShopMenuItem
import com.example.ui.AwaazUiState
import com.example.ui.components.AwaazDrawableOrAsyncImage
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import kotlin.math.roundToInt

@Composable
fun ShopScreen(
  uiState: AwaazUiState,
  onSelectShop: (String) -> Unit,
  onSelectRadius: (Int) -> Unit,
  onSelectFulfillmentType: (OrderFulfillmentType) -> Unit,
  onAddToCart: (ShopMenuItem) -> Unit,
  onDecrementCartItem: (String) -> Unit,
  onPlaceOrder: (fulfillmentType: OrderFulfillmentType, deliveryLocation: String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var selectedCategory by remember { mutableStateOf(ShopCategory.ALL) }
  var deliverySpot by remember { mutableStateOf("Main Student Plaza") }

  val shopsInRadius = remember(uiState.shops, uiState.selectedShopRadiusMeters) {
    uiState.shops.filter { it.distanceMeters <= uiState.selectedShopRadiusMeters }
  }

  val filteredShops = remember(shopsInRadius, selectedCategory) {
    if (selectedCategory == ShopCategory.ALL) shopsInRadius
    else shopsInRadius.filter { it.category == selectedCategory }
  }

  val activeShop = remember(filteredShops, uiState.selectedShopId, shopsInRadius, uiState.shops) {
    filteredShops.firstOrNull { it.id == uiState.selectedShopId }
      ?: filteredShops.firstOrNull()
      ?: shopsInRadius.firstOrNull()
      ?: uiState.shops.first()
  }

  val fulfillmentType = uiState.selectedFulfillmentType

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Surrounding Campus Shops & Custom Map",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
        )
        Text(
          text = "Self-drawn campus radar showing all nearby shops within ${CampusShopCatalog.formatDistance(uiState.selectedShopRadiusMeters)} and 360° bearings.",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }
    }

    // 1. Radius / Degree Coverage Filter Pills
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CampusShopCatalog.radiusOptionsMeters) { radius ->
          val selected = uiState.selectedShopRadiusMeters == radius
          val label = if (radius >= 1000) "All Nearby (1 km · 360°)" else "Within ${radius}m"
          AwaazGlowSurface(
            onClick = { onSelectRadius(radius) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) palette.primary else palette.card,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
            modifier = Modifier.testTag("shop_radius_$radius"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (selected) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }
    }

    // 2. 100% Custom Self-Drawn Campus Map (Canvas — Not Google Maps, Not AI Image)
    item {
      SelfDrawnCampusDeliveryMap(
        shops = filteredShops,
        selectedShop = activeShop,
        radiusMeters = uiState.selectedShopRadiusMeters,
        fulfillmentType = fulfillmentType,
        onSelectShop = onSelectShop,
      )
    }

    // 3. Shop Category Filter
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ShopCategory.entries) { category ->
          val selected = category == selectedCategory
          AwaazGlowSurface(
            onClick = { selectedCategory = category },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) palette.primary else palette.card,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = category.label,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = if (selected) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
          }
        }
      }
    }

    // 4. All Surrounding Shops & Items Table Box (Structured Notebook-Lined Directory)
    item {
      NotebookLedgerBox(
        title = "Nearby Shops & Available Items (${filteredShops.size} shops)",
        subtitle = "Every shop visible on the map within range, separated cleanly with its full menu.",
        modifier = Modifier.testTag("shop_directory_table"),
      ) {
        if (filteredShops.isEmpty()) {
          Text(
            text = "No shops in this category within ${CampusShopCatalog.formatDistance(uiState.selectedShopRadiusMeters)}. Try selecting 'All Shops' or expanding the range.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(14.dp),
          )
        } else {
          filteredShops.forEachIndexed { shopIndex, shop ->
            val isSelectedShop = shop.id == activeShop.id
            Column(modifier = Modifier.fillMaxWidth()) {
              // Shop Header Row inside table
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (isSelectedShop) palette.softTint.copy(alpha = 0.55f) else palette.pill.copy(alpha = 0.45f))
                  .clickable { onSelectShop(shop.id) }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("shop_card_${shop.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Column {
                    Text(
                      text = shop.name,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = palette.textPrimary,
                    )
                    Text(
                      text = "${shop.locationLabel} · ${CampusShopCatalog.formatDistance(shop.distanceMeters)} (${shop.bearingLabel})",
                      style = MaterialTheme.typography.labelSmall,
                      color = palette.textSecondary,
                    )
                  }
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = if (isSelectedShop) "Selected on Map" else "Tap to Pin",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                  Text(
                    text = "Pickup ${shop.pickupMinutes}m · Deliv ${shop.deliveryMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                }
              }
              HorizontalDivider(color = palette.chipOutline)

              // Every item inside this shop listed cleanly on ruled rows
              shop.items.forEachIndexed { itemIdx, item ->
                val qty = uiState.cartEntries.firstOrNull { it.item.id == item.id }?.quantity ?: 0
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  AwaazDrawableOrAsyncImage(
                    imageKeyOrUri = item.imageKey,
                    contentDescription = item.name,
                    modifier = Modifier
                      .size(54.dp)
                      .clip(RoundedCornerShape(10.dp)),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = item.name,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = palette.textPrimary,
                    )
                    Text(
                      text = item.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = item.priceLabel,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = palette.primary,
                    )
                  }

                  if (qty == 0) {
                    AwaazGlowButton(
                      onClick = { onAddToCart(item) },
                      colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                      modifier = Modifier
                        .height(40.dp)
                        .testTag("add_item_${item.id}"),
                    ) {
                      Icon(Icons.Filled.Add, contentDescription = "Add ${item.name}", tint = Color.White, modifier = Modifier.size(15.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Add", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                  } else {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      AwaazGlowSurface(
                        onClick = { onDecrementCartItem(item.id) },
                        shape = CircleShape,
                        color = palette.pill,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(34.dp),
                      ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                          Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                        }
                      }
                      Text(
                        text = qty.toString(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                      )
                      AwaazGlowSurface(
                        onClick = { onAddToCart(item) },
                        shape = CircleShape,
                        color = palette.primary,
                        modifier = Modifier.size(34.dp),
                      ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                          Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                      }
                    }
                  }
                }
                if (itemIdx < shop.items.lastIndex) {
                  HorizontalDivider(color = palette.border)
                }
              }

              if (shopIndex < filteredShops.lastIndex) {
                HorizontalDivider(thickness = 1.5.dp, color = palette.chipOutline)
              }
            }
          }
        }
      }
    }

    // 5. Bottom Fulfillment Option & Checkout Table Box (Always Visible at Bottom of Shop)
    item {
      val cartShop = uiState.cartEntries.firstOrNull()?.let { entry ->
        CampusShopCatalog.shops.firstOrNull { it.id == entry.item.shopId }
      } ?: activeShop

      NotebookLedgerBox(
        title = "How Would You Like Your Order?",
        subtitle = "Tap either option below — your order follows exactly the option you select.",
        modifier = Modifier.testTag("shop_fulfillment_box"),
      ) {
        // Option 1: Pick Up at Shop
        val pickupSelected = fulfillmentType == OrderFulfillmentType.PICKUP
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(if (pickupSelected) palette.softTint.copy(alpha = 0.55f) else Color.Transparent)
            .clickable { onSelectFulfillmentType(OrderFulfillmentType.PICKUP) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("fulfillment_pickup"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (pickupSelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (pickupSelected) palette.primary else palette.textSecondary,
          )
          Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Pick Up at Shop",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = "Go to ${cartShop.name} (${cartShop.pickupCounterNote}) and collect your order yourself in ~${cartShop.pickupMinutes} min.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
        HorizontalDivider(color = palette.border)

        // Option 2: Shop Delivers to You
        val deliverySelected = fulfillmentType == OrderFulfillmentType.DELIVERY
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(if (deliverySelected) palette.softTint.copy(alpha = 0.55f) else Color.Transparent)
            .clickable { onSelectFulfillmentType(OrderFulfillmentType.DELIVERY) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("fulfillment_delivery"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (deliverySelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (deliverySelected) palette.primary else palette.textSecondary,
          )
          Icon(Icons.Filled.DeliveryDining, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Shop Delivers Where You Are",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = "The shop brings your order right to your current campus spot in ~${cartShop.deliveryMinutes} min.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
        HorizontalDivider(color = palette.chipOutline)

        if (fulfillmentType == OrderFulfillmentType.DELIVERY) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = deliverySpot,
              onValueChange = { deliverySpot = it },
              label = { Text("Where You Are on Campus") },
              leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.border,
              ),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              val presets = listOf("Main Student Plaza", "Library North Entrance", "Hostel Gate B", "Science Block Steps")
              items(presets) { spot ->
                AwaazGlowSurface(
                  onClick = { deliverySpot = spot },
                  shape = RoundedCornerShape(10.dp),
                  color = if (deliverySpot == spot) palette.softTint else palette.pill,
                  border = BorderStroke(1.dp, palette.border),
                ) {
                  Text(
                    text = spot,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }
          HorizontalDivider(color = palette.border)
        }

        // Cart Summary & Place Order Row
        if (uiState.cartEntries.isEmpty()) {
          Text(
            text = "Add any item from the shop list above to confirm your ${fulfillmentType.shortLabel.lowercase()} order.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          Column(modifier = Modifier.fillMaxWidth()) {
            uiState.cartEntries.forEach { entry ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${entry.quantity}× ${entry.item.name}",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.textPrimary,
                )
                Text(
                  text = entry.item.priceLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.primary,
                )
              }
              HorizontalDivider(color = palette.border)
            }

            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Order Total (${uiState.cartItemCount} items)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(uiState.cartTotalFormatted, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
              }

              AwaazGlowButton(
                onClick = { onPlaceOrder(fulfillmentType, deliverySpot) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("shop_place_order_button"),
              ) {
                Icon(
                  imageVector = if (fulfillmentType == OrderFulfillmentType.PICKUP) Icons.Filled.Storefront else Icons.Filled.DeliveryDining,
                  contentDescription = null,
                  tint = Color.White,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (fulfillmentType == OrderFulfillmentType.PICKUP) {
                    "Order for Shop Pickup · ${uiState.cartTotalFormatted}"
                  } else {
                    "Deliver Where I Am · ${uiState.cartTotalFormatted}"
                  },
                  color = Color.White,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
              }
            }
          }
        }
      }
    }

    // 6. Orders Ledger Box
    if (uiState.orders.isNotEmpty()) {
      item {
        NotebookLedgerBox(
          title = "Your Campus Orders (${uiState.orders.size})",
          subtitle = "Confirmed pickup and delivery history",
        ) {
          uiState.orders.forEachIndexed { index, order ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(order.shopName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(order.totalLabel, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primary)
              }
              Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                Text(
                  text = "${order.status} · ${order.deliveryLocation} (${formatRelativeTime(order.createdAtMillis)})",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.primary,
                )
              }
            }
            if (index < uiState.orders.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }
}

@Composable
private fun SelfDrawnCampusDeliveryMap(
  shops: List<CampusShop>,
  selectedShop: CampusShop,
  radiusMeters: Int,
  fulfillmentType: OrderFulfillmentType,
  onSelectShop: (String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val mapBg = if (palette.isDark) Color(0xFF1A0F0C) else Color(0xFFF6EFE7)
  val campusZoneColor = if (palette.isDark) Color(0xFF331C16) else Color(0xFFEDDCD4)
  val roadColor = if (palette.isDark) Color(0xFF472922) else Color(0xFFFFFFFF)
  val roadBorderColor = if (palette.isDark) Color(0xFF5D382F) else Color(0xFFDCC9BE)
  val courtyardColor = if (palette.isDark) Color(0xFF281612) else Color(0xFFE7D4CA)

  val etaMinutes = if (fulfillmentType == OrderFulfillmentType.PICKUP) {
    selectedShop.pickupMinutes
  } else {
    selectedShop.deliveryMinutes
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = palette.card,
    border = BorderStroke(1.2.dp, palette.chipOutline),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shop_custom_map"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(palette.softTint.copy(alpha = 0.72f))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.Explore, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
          Column {
            Text(
              text = "Custom Self-Drawn Campus Radar",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = "${shops.size} shops within ${CampusShopCatalog.formatDistance(radiusMeters)} · ${selectedShop.bearingLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
          }
        }
        Surface(shape = RoundedCornerShape(10.dp), color = palette.card, border = BorderStroke(1.dp, palette.border)) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = palette.primary, modifier = Modifier.size(13.dp))
            Text(
              text = "${CampusShopCatalog.formatDistance(selectedShop.distanceMeters)} · ${etaMinutes}m",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
          }
        }
      }
      HorizontalDivider(color = palette.chipOutline)

      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(276.dp)
          .padding(12.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
      ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val youX = 0.50f
        val youY = 0.50f

        Canvas(modifier = Modifier.fillMaxSize()) {
          drawRect(color = mapBg)

          // Campus courtyards
          drawRoundRect(
            color = courtyardColor,
            topLeft = Offset(size.width * 0.06f, size.height * 0.08f),
            size = Size(size.width * 0.24f, size.height * 0.25f),
            cornerRadius = CornerRadius(18f, 18f),
          )
          drawRoundRect(
            color = courtyardColor,
            topLeft = Offset(size.width * 0.70f, size.height * 0.64f),
            size = Size(size.width * 0.24f, size.height * 0.26f),
            cornerRadius = CornerRadius(18f, 18f),
          )

          // Roads
          val roadStroke = 16.dp.toPx()
          val outlineStroke = 19.dp.toPx()
          listOf(0.36f, 0.64f).forEach { y ->
            drawLine(roadBorderColor, Offset(0f, size.height * y), Offset(size.width, size.height * y), outlineStroke)
            drawLine(roadColor, Offset(0f, size.height * y), Offset(size.width, size.height * y), roadStroke)
          }
          listOf(0.38f, 0.62f).forEach { x ->
            drawLine(roadBorderColor, Offset(size.width * x, 0f), Offset(size.width * x, size.height), outlineStroke)
            drawLine(roadColor, Offset(size.width * x, 0f), Offset(size.width * x, size.height), roadStroke)
          }

          // Central campus quad
          drawRoundRect(
            color = campusZoneColor,
            topLeft = Offset(size.width * 0.36f, size.height * 0.34f),
            size = Size(size.width * 0.28f, size.height * 0.32f),
            cornerRadius = CornerRadius(24f, 24f),
          )

          // Concentric degree / distance radar rings centered on You
          val center = Offset(size.width * youX, size.height * youY)
          listOf(0.24f, 0.42f, 0.60f).forEach { fraction ->
            drawCircle(
              color = palette.primary.copy(alpha = 0.20f),
              radius = size.minDimension * fraction,
              center = center,
              style = Stroke(width = 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)),
            )
          }

          // Route line from active shop pin to You
          val shopOffset = Offset(size.width * selectedShop.mapX, size.height * selectedShop.mapY)
          drawLine(
            color = palette.primary,
            start = shopOffset,
            end = center,
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
          )

          drawCircle(color = palette.primary.copy(alpha = 0.22f), radius = 18.dp.toPx(), center = center)
          drawCircle(color = palette.primary, radius = 8.dp.toPx(), center = center)
        }

        // Compass Labels N / S / E / W
        Text("N · 0°", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary, modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp))
        Text("S · 180°", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
        Text("W", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary, modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
        Text("E", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))

        // You Marker
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = palette.primary,
          modifier = Modifier.offset {
            IntOffset((widthPx * youX).roundToInt() - 40, (heightPx * youY).roundToInt() + 14)
          },
        ) {
          Text(
            text = "You",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }

        // Surrounding Shop Pins
        shops.forEach { shop ->
          val isSelected = shop.id == selectedShop.id
          val shortName = shop.name.split(" ").take(2).joinToString(" ")
          AwaazGlowSurface(
            onClick = { onSelectShop(shop.id) },
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) palette.primary else palette.card,
            border = BorderStroke(1.2.dp, if (isSelected) Color.White else palette.primary),
            shadowElevation = if (isSelected) 5.dp else 2.dp,
            modifier = Modifier
              .offset {
                IntOffset(
                  ((widthPx * shop.mapX).roundToInt() - 74).coerceIn(6, (widthPx - 148).toInt().coerceAtLeast(6)),
                  ((heightPx * shop.mapY).roundToInt() - 28).coerceIn(18, (heightPx - 56).toInt().coerceAtLeast(18)),
                )
              }
              .testTag("map_pin_${shop.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = shop.name,
                tint = if (isSelected) Color.White else palette.primary,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = "$shortName · ${shop.distanceMeters}m",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) Color.White else palette.textPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

package cl.restaurant.menu.model

class ItemMesa(
    val itemMenu: ItemMenu,
    val cantidad: Int
) {
    fun calcularSubtotal(): Int {
        return itemMenu.precio * cantidad
    }
}
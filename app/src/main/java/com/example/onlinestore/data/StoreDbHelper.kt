package com.example.onlinestore.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.onlinestore.model.User
import com.example.onlinestore.model.Product
import com.example.onlinestore.model.CartItem

/**
 * StoreDbHelper
 * Maneja la lógica de persistencia usando SQLite:
 *  - Tabla de usuarios (registro / login)
 *  - Tabla de productos (CRUD) con imageUri opcional
 *  - Tabla de carrito de compras
 */
class StoreDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "online_store.db"
        private const val DATABASE_VERSION = 2  // bump to 2 to add image_uri

        // Users
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_NAME = "name"
        private const val COLUMN_USER_EMAIL = "email"
        private const val COLUMN_USER_PASSWORD = "password"

        // Products
        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_PRODUCT_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "name"
        private const val COLUMN_PRODUCT_DESCRIPTION = "description"
        private const val COLUMN_PRODUCT_PRICE = "price"
        private const val COLUMN_PRODUCT_IMAGE_URI = "image_uri"

        // Cart
        private const val TABLE_CART = "cart"
        private const val COLUMN_CART_ID = "id"
        private const val COLUMN_CART_PRODUCT_ID = "product_id"
        private const val COLUMN_CART_PRODUCT_NAME = "product_name"
        private const val COLUMN_CART_QUANTITY = "quantity"
        private const val COLUMN_CART_PRICE = "price"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """CREATE TABLE $TABLE_USERS(
            $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_USER_NAME TEXT NOT NULL,
            $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
            $COLUMN_USER_PASSWORD TEXT NOT NULL
        );""".trimIndent()

        val createProductsTable = """CREATE TABLE $TABLE_PRODUCTS(
            $COLUMN_PRODUCT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_PRODUCT_NAME TEXT NOT NULL,
            $COLUMN_PRODUCT_DESCRIPTION TEXT,
            $COLUMN_PRODUCT_PRICE REAL NOT NULL,
            $COLUMN_PRODUCT_IMAGE_URI TEXT
        );""".trimIndent()

        val createCartTable = """CREATE TABLE $TABLE_CART(
            $COLUMN_CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_CART_PRODUCT_ID INTEGER NOT NULL,
            $COLUMN_CART_PRODUCT_NAME TEXT NOT NULL,
            $COLUMN_CART_QUANTITY INTEGER NOT NULL,
            $COLUMN_CART_PRICE REAL NOT NULL
        );""".trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createProductsTable)
        db.execSQL(createCartTable)

        // Insertar 8 productos iniciales de ejemplo (joyería)
        insertInitialProducts(db)
    }

    private fun insertInitialProducts(db: SQLiteDatabase) {
        fun insert(name: String, desc: String, price: Double, imageUri: String? = null) {
            val values = ContentValues().apply {
                put(COLUMN_PRODUCT_NAME, name)
                put(COLUMN_PRODUCT_DESCRIPTION, desc)
                put(COLUMN_PRODUCT_PRICE, price)
                put(COLUMN_PRODUCT_IMAGE_URI, imageUri)
            }
            db.insert(TABLE_PRODUCTS, null, values)
        }

        insert("Cadena de oro 18K", "Cadena fina de oro amarillo 18 quilates, ideal para uso diario.", 1_299_000.0)
        insert("Pulsera de plata 925", "Pulsera clásica de plata 925 con eslabones brillantes.", 349_000.0)
        insert("Aretes de perla", "Aretes tipo topo con perla cultivada y poste en plata hipoalergénica.", 259_000.0)
        insert("Anillo de compromiso", "Anillo solitario en plata con circonia central talla brillante.", 599_000.0)
        insert("Collar corazón dorado", "Collar en acero bañado en oro con dije de corazón pequeño.", 199_000.0)
        insert("Topos de zirconia", "Juego de topos con zirconia blanca, cierre mariposa.", 149_000.0)
        insert("Pulsera de cuero unisex", "Pulsera de cuero genuino con detalles metálicos en acero.", 99_000.0)
        insert("Choker minimalista", "Choker rígido en acero quirúrgico, acabado espejo, estilo minimalista.", 179_000.0)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // add image_uri column if not present
            db.execSQL("ALTER TABLE $TABLE_PRODUCTS ADD COLUMN $COLUMN_PRODUCT_IMAGE_URI TEXT")
        }
    }

    // region Users

    fun insertUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, user.name)
            put(COLUMN_USER_EMAIL, user.email)
            put(COLUMN_USER_PASSWORD, user.password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun getUserByEmailAndPassword(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID, COLUMN_USER_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PASSWORD),
            "$COLUMN_USER_EMAIL = ? AND $COLUMN_USER_PASSWORD = ?",
            arrayOf(email, password),
            null,
            null,
            null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getLong(0),
                name = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
        }
        cursor.close()
        return user
    }

    fun getUserById(id: Long): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID, COLUMN_USER_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PASSWORD),
            "$COLUMN_USER_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getLong(0),
                name = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
        }
        cursor.close()
        return user
    }

    // endregion

    // region Products

    fun insertProduct(product: Product): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_NAME, product.name)
            put(COLUMN_PRODUCT_DESCRIPTION, product.description)
            put(COLUMN_PRODUCT_PRICE, product.price)
            put(COLUMN_PRODUCT_IMAGE_URI, product.imageUri)
        }
        return db.insert(TABLE_PRODUCTS, null, values)
    }

    fun updateProduct(product: Product): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_NAME, product.name)
            put(COLUMN_PRODUCT_DESCRIPTION, product.description)
            put(COLUMN_PRODUCT_PRICE, product.price)
            put(COLUMN_PRODUCT_IMAGE_URI, product.imageUri)
        }
        return db.update(
            TABLE_PRODUCTS,
            values,
            "$COLUMN_PRODUCT_ID = ?",
            arrayOf(product.id.toString())
        )
    }

    fun deleteProduct(id: Long): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_PRODUCTS,
            "$COLUMN_PRODUCT_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getAllProducts(): List<Product> {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_PRODUCTS,
            arrayOf(COLUMN_PRODUCT_ID, COLUMN_PRODUCT_NAME, COLUMN_PRODUCT_DESCRIPTION, COLUMN_PRODUCT_PRICE, COLUMN_PRODUCT_IMAGE_URI),
            null,
            null,
            null,
            null,
            "$COLUMN_PRODUCT_NAME ASC"
        )
        val list = mutableListOf<Product>()
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Product(
                        id = cursor.getLong(0),
                        name = cursor.getString(1),
                        description = cursor.getString(2),
                        price = cursor.getDouble(3),
                        imageUri = cursor.getString(4)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // endregion

    // region Cart

    fun addToCart(product: Product, quantity: Int): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CART_PRODUCT_ID, product.id)
            put(COLUMN_CART_PRODUCT_NAME, product.name)
            put(COLUMN_CART_QUANTITY, quantity)
            put(COLUMN_CART_PRICE, product.price)
        }
        return db.insert(TABLE_CART, null, values)
    }

    fun getCartItems(): List<CartItem> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CART,
            arrayOf(COLUMN_CART_ID, COLUMN_CART_PRODUCT_ID, COLUMN_CART_PRODUCT_NAME, COLUMN_CART_QUANTITY, COLUMN_CART_PRICE),
            null,
            null,
            null,
            null,
            null
        )
        val list = mutableListOf<CartItem>()
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    CartItem(
                        id = cursor.getLong(0),
                        productId = cursor.getLong(1),
                        productName = cursor.getString(2),
                        quantity = cursor.getInt(3),
                        price = cursor.getDouble(4)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun clearCart() {
        val db = writableDatabase
        db.delete(TABLE_CART, null, null)
    }

    // endregion
}

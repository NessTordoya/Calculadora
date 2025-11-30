package com.example.calculadora
//Define el paquete donde se encuentra esta clase

import androidx.appcompat.app.AppCompatActivity // Importa la clase base para Activities.
import android.os.Bundle // Contiene datos para la Activity (necesario para onCreate).
import android.widget.Button // Clase para manejar los botones de la interfaz.
import android.widget.TextView // Clase para manejar la pantalla de visualización.
import kotlin.math.* // Importa funciones matemáticas avanzadas como sin, cos, log, pow, etc.

class MainActivity : AppCompatActivity() {

    // --- VARIABLES DE ESTADO GLOBALES ---
    // Estas variables mantienen el estado de la calculadora durante toda la vida de la Activity.
    // 'lateinit' indica que esta variable no se inicializará inmediatamente
    private lateinit var display: TextView

    // Se almacena el número que se está introduciendo actualmente o el resultado.
    private var currentNumber: String = ""

    // Almacena el operador matemático (+, -, *, /, ^) que se seleccione.
    private var currentOperator: String = ""

    // Almacena el primer número de la operación.
    private var firstOperand: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Cargamos el archivo de layout 'activity_main.xml'.
        // Android seleccionará automáticamente el layout de 'layout-land' si el dispositivo está en horizontal.
        setContentView(R.layout.activity_main)

        //Obtenemos las vistas de la pantalla
        display = findViewById(R.id.textView_display)

        // Conectamos los botones básicos igual en los layout
        // Como estos botones existen tanto en la vista vertical como en la horizontal.
        val buttonClear: Button = findViewById(R.id.button_clear)
        val buttonAdd: Button = findViewById(R.id.button_add)
        val buttonSub: Button = findViewById(R.id.button_sub)
        val buttonMul: Button = findViewById(R.id.button_mul)
        val buttonDiv: Button = findViewById(R.id.button_div)
        val buttonEquals: Button = findViewById(R.id.button_equals)
        val buttonDot: Button = findViewById(R.id.button_dot)

        // creamos una lista de IDs de botones y se mapea cada ID a su obj.Button.
        // Esto permite asignar el mismo Listener a todos los botones numéricos de manera que sea eficiente para nuestra aplicación
        val buttonsNumbers = listOf(
            R.id.button_0, R.id.button_1, R.id.button_2, R.id.button_3,
            R.id.button_4, R.id.button_5, R.id.button_6, R.id.button_7,
            R.id.button_8, R.id.button_9
        ).map { findViewById<Button>(it) }


        // Enlazamos los botones científicos
        // Este operador '?' hace que estas variables sean NULLEABLES.
        // Si se carga en modo VERTICAL, findViewById devolverá 'null' (ID no existe en este ayout).
        // Si se carga en modo HORIZONTAL, devolverá el objeto Button.
        val buttonSin: Button? = findViewById<Button>(R.id.button_sin)
        val buttonCos: Button? = findViewById<Button>(R.id.button_cos)
        val buttonLog: Button? = findViewById<Button>(R.id.button_log)
        val buttonTan: Button? = findViewById<Button>(R.id.button_tan)
        val buttonSqrt: Button? = findViewById<Button>(R.id.button_sqrt)
        val buttonPow: Button? = findViewById<Button>(R.id.button_pow)


        // Configuramos listeners numériicos
        // Iteramos sobre la lista de botones numéricos y asignaremos el Listener 'appendNumber'.
        buttonsNumbers.forEach { button ->
            // Cuando se presiona dicho botón, llama a appendNumber con el texto del botón (como por ejem: "8").
            button.setOnClickListener { appendNumber(button.text.toString()) }
        }

        buttonDot.setOnClickListener { appendNumber(".") }
        buttonClear.setOnClickListener { clear() }

        // Los operadores al presionarlos, establecen el operador actual y se prepara  el 'firstOperand'.
        buttonAdd.setOnClickListener { setOperator("+") }
        buttonSub.setOnClickListener { setOperator("-") }
        buttonMul.setOnClickListener { setOperator("*") }
        buttonDiv.setOnClickListener { setOperator("/") }

        // Botón Igual:será la función de cálculo final.
        buttonEquals.setOnClickListener { performCalculation() }


        // Configuramos listeners científicos (con el uso del operador seguro en este caso '?.' )
        // El Listener solo se asigna si el botón NO es 'null' que se encuentre en el layout horizontal.
        // Uso de '::' y funciones lambda para simplificar el código sobre el concepto(it).

        buttonSin?.setOnClickListener { performScientificOperation { sin(Math.toRadians(it)) } }
        buttonCos?.setOnClickListener { performScientificOperation { cos(Math.toRadians(it)) } }

        // El logaritmo requiere que el valor sea > 0, se gestiona el error
        buttonLog?.setOnClickListener { performScientificOperation { if (it > 0) log10(it) else Double.NaN } }

        buttonTan?.setOnClickListener { performScientificOperation { tan(Math.toRadians(it)) } }

        // La raíz cuadrada requiere que el valor sea >= 0.
        buttonSqrt?.setOnClickListener { performScientificOperation { if (it >= 0) sqrt(it) else Double.NaN } }

        // La potencia se trata como un operador básico (requiere dos operandos).
        buttonPow?.setOnClickListener { setOperator("^") }
    }
//Funciones de lógica
    //Añadimos dígitos o el punto decimal al número actual.

    private fun appendNumber(number: String) {
        // Limita mosla longitud del número para evitar desbordamiento.
        if (currentNumber.length < 15) {
            // Si el número actual es "0" y el nuevo dígito no es el punto, lo reemplaza.
            if (currentNumber == "0" && number != ".") currentNumber = number
            // Evitaremos que se introduzcan múltiples puntos decimales.
            else if (number == "." && currentNumber.contains(".")) return
            else currentNumber += number

            // Actualiza la pantalla.
            display.text = currentNumber
        }
    }


     // Establecemos el operador para la siguiente operación binaria (+, -, *, /, ^).

    private fun setOperator(operator: String) {
        if (currentNumber.isNotEmpty()) {
            // Si hay un operador pendiente, primero que resuelva la operación anterior antes de establecer el nuevo.
            performCalculation()

            // Almacena el número actual como el primer operando.
            firstOperand = currentNumber.toDouble()

            // Establece el nuevo operador.
            currentOperator = operator

            // Reinicia el número actual para recibir el segundo operando.
            currentNumber = ""
        }
    }

    //Ejecuta una operación científica (unaria: sin, cos, log, sqrt).

    private fun performScientificOperation(operation: (Double) -> Double) {
        // Intentamos obtener el valor de currentNumber o de la pantalla si currentNumber está vacío.
        val value = currentNumber.toDoubleOrNull() ?: display.text.toString().toDoubleOrNull()

        if (value != null) {
            // Ejecutamos la función lambda (la operación específica, ej: sin(x)).
            val result = operation(value)

            // Comprueba si el resultado es Error (NaN o Infinito).
            val displayText = if (result.isNaN() || result.isInfinite()) "Error" else result.toString()
            display.text = displayText

            // Guardamos el resultado como el nuevo currentNumber para encadenar operaciones.
            currentNumber = displayText
        }
    }

    //Ejecuta la operación binaria almacenada (usada por '=' y al cambiar de operador).

    private fun performCalculation() {
        // Sacamos si no hay un segundo número o un operador.
        if (currentNumber.isEmpty() || currentOperator.isEmpty()) return

        // Obtiene el segundo operando, y si no es un número válido.
        val secondOperand = currentNumber.toDoubleOrNull() ?: return
        var result = Double.NaN

        // Ejecuta la operación basada en el operador actual.
        when (currentOperator) {
            "+" -> result = firstOperand + secondOperand
            "-" -> result = firstOperand - secondOperand
            "*" -> result = firstOperand * secondOperand
            // Maneja la división por cero con Double.NaN (que se convertirá en "Error").
            "/" -> result = if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
            // Maneja la operación de potencia (^) que se definió en el layout horizontal.
            "^" -> result = firstOperand.pow(secondOperand)
        }

        // Manejamos tambien errores al operar de nuestra aplicación
        if (result.isNaN() || result.isInfinite()) {
            display.text = "Error"
        } else {
            // Observaremos el resultado.
            display.text = result.toString()
        }

        // Reinicia las variables de estado para la siguiente operación.
        currentNumber = if (display.text == "Error") "" else display.text.toString()
        currentOperator = ""
        firstOperand = 0.0
    }

    //Reiniciamos todas las variables de estado a sus valores iniciales.

    private fun clear() {
        currentNumber = ""
        currentOperator = ""
        firstOperand = 0.0
        display.text = "0"
    }
}
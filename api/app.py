from flask import Flask, request, jsonify
from flask_cors import CORS
from flask_sqlalchemy import SQLAlchemy
from datetime import datetime
import requests

app = Flask(__name__)
CORS(app)

# Configuracion PostgreSQL
app.config["SQLALCHEMY_DATABASE_URI"] = "postgresql+pg8000://postgres:243019@localhost:5432/imc_db"
app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False

db = SQLAlchemy(app)

MEALDB_BASE = "https://www.themealdb.com/api/json/v1/1"


# Modelo Historial IMC
class HistorialIMC(db.Model):
    __tablename__ = "historial_imc"
    id = db.Column(db.Integer, primary_key=True)
    fecha = db.Column(db.DateTime, default=datetime.utcnow)
    peso = db.Column(db.Float, nullable=False)
    altura = db.Column(db.Float, nullable=False)
    edad = db.Column(db.Integer, nullable=True)
    sexo = db.Column(db.String(10), nullable=False)
    imc = db.Column(db.Float, nullable=False)
    categoria = db.Column(db.String(50), nullable=False)
    color = db.Column(db.String(10), nullable=False)
    peso_ideal = db.Column(db.Float, nullable=False)
    peso_minimo_saludable = db.Column(db.Float, nullable=False)
    peso_maximo_saludable = db.Column(db.Float, nullable=False)
    diferencia_peso = db.Column(db.Float, nullable=False)

    def to_dict(self):
        return {
            "id": self.id,
            "fecha": self.fecha.isoformat(),
            "peso": self.peso,
            "altura": self.altura,
            "edad": self.edad,
            "sexo": self.sexo,
            "imc": self.imc,
            "categoria": self.categoria,
            "color": self.color,
            "peso_ideal": self.peso_ideal,
            "peso_minimo_saludable": self.peso_minimo_saludable,
            "peso_maximo_saludable": self.peso_maximo_saludable,
            "diferencia_peso": self.diferencia_peso
        }


def clasificar_imc(imc):
    if imc < 18.5:
        return "Bajo peso", "#2196F3", "Tu IMC indica bajo peso. Es importante consumir alimentos nutritivos y consultar a un especialista."
    elif 18.5 <= imc < 25:
        return "Peso normal", "#4CAF50", "Excelente! Tu IMC está dentro del rango saludable. Mantén una dieta equilibrada y ejercicio regular."
    elif 25 <= imc < 30:
        return "Sobrepeso", "#FF9800", "Tu IMC indica sobrepeso. Considera aumentar la actividad física y revisar tu alimentación."
    elif 30 <= imc < 35:
        return "Obesidad grado I", "#F44336", "Tu IMC indica obesidad. Es recomendable consultar a un profesional de la salud."
    elif 35 <= imc < 40:
        return "Obesidad grado II", "#D32F2F", "Tu IMC indica obesidad grado II. Busca orientación médica para un plan adecuado."
    else:
        return "Obesidad grado III", "#B71C1C", "Tu IMC indica obesidad grado III. Es fundamental recibir atención médica especializada."


def peso_ideal(altura_cm, sexo):
    if sexo.lower() == "mujer":
        return 45.5 + 0.91 * (altura_cm - 152)
    else:
        return 50 + 0.91 * (altura_cm - 152)


@app.route("/api/imc", methods=["POST"])
def calcular_imc():
    data = request.get_json()
    peso = data.get("peso")
    altura = data.get("altura")
    edad = data.get("edad")
    sexo = data.get("sexo", "hombre")

    if not peso or not altura:
        return jsonify({"error": "Faltan campos obligatorios: peso y altura"}), 400

    altura_m = altura / 100.0
    imc = round(peso / (altura_m ** 2), 2)

    categoria, color, recomendacion = clasificar_imc(imc)
    pi = round(peso_ideal(altura, sexo), 2)
    peso_min = round(18.5 * (altura_m ** 2), 2)
    peso_max = round(24.9 * (altura_m ** 2), 2)
    diferencia = round(peso - pi, 2)

    # Guardar en PostgreSQL
    registro = HistorialIMC(
        peso=peso,
        altura=altura,
        edad=edad,
        sexo=sexo,
        imc=imc,
        categoria=categoria,
        color=color,
        peso_ideal=pi,
        peso_minimo_saludable=peso_min,
        peso_maximo_saludable=peso_max,
        diferencia_peso=diferencia
    )
    db.session.add(registro)
    db.session.commit()

    return jsonify({
        "imc": imc,
        "categoria": categoria,
        "color": color,
        "recomendacion": recomendacion,
        "peso_ideal": pi,
        "peso_minimo_saludable": peso_min,
        "peso_maximo_saludable": peso_max,
        "diferencia_peso": diferencia,
        "edad": edad,
        "sexo": sexo
    })


@app.route("/api/imc/historial", methods=["GET"])
def obtener_historial():
    try:
        registros = HistorialIMC.query.order_by(HistorialIMC.fecha.desc()).all()
        return jsonify({"historial": [r.to_dict() for r in registros]})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/imc/historial/<int:id>", methods=["DELETE"])
def eliminar_registro(id):
    try:
        registro = HistorialIMC.query.get(id)
        if not registro:
            return jsonify({"error": "Registro no encontrado"}), 404
        db.session.delete(registro)
        db.session.commit()
        return jsonify({"mensaje": "Registro eliminado"})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/categorias", methods=["GET"])
def listar_categorias():
    try:
        r = requests.get(f"{MEALDB_BASE}/list.php?c=list", timeout=10)
        data = r.json()
        categorias = [c["strCategory"] for c in data.get("meals", [])]
        return jsonify({"categorias": categorias})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/recetas", methods=["GET"])
def listar_recetas():
    categoria = request.args.get("categoria")
    try:
        if categoria:
            r = requests.get(f"{MEALDB_BASE}/filter.php?c={categoria}", timeout=10)
        else:
            r = requests.get(f"{MEALDB_BASE}/search.php?s=", timeout=10)
        data = r.json()
        meals = data.get("meals", []) or []
        recetas = []
        for m in meals[:20]:
            recetas.append({
                "id": m["idMeal"],
                "nombre": m["strMeal"],
                "imagen": m["strMealThumb"],
                "categoria": categoria or m.get("strCategory", ""),
            })
        return jsonify({"recetas": recetas})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/recetas/<id>", methods=["GET"])
def detalle_receta(id):
    try:
        r = requests.get(f"{MEALDB_BASE}/lookup.php?i={id}", timeout=10)
        data = r.json()
        meals = data.get("meals", [])
        if not meals:
            return jsonify({"error": "Receta no encontrada"}), 404
        m = meals[0]
        ingredientes = []
        for i in range(1, 21):
            ing = m.get(f"strIngredient{i}")
            med = m.get(f"strMeasure{i}")
            if ing and ing.strip():
                ingredientes.append({"nombre": ing, "cantidad": med or ""})
        receta = {
            "id": m["idMeal"],
            "nombre": m["strMeal"],
            "imagen": m["strMealThumb"],
            "categoria": m.get("strCategory", ""),
            "area": m.get("strArea", ""),
            "instrucciones": m.get("strInstructions", ""),
            "ingredientes": ingredientes,
            "youtube": m.get("strYoutube", "")
        }
        return jsonify(receta)
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/receta-aleatoria", methods=["GET"])
def receta_aleatoria():
    try:
        r = requests.get(f"{MEALDB_BASE}/random.php", timeout=10)
        data = r.json()
        meals = data.get("meals", [])
        if not meals:
            return jsonify({"error": "No se pudo obtener receta"}), 500
        m = meals[0]
        ingredientes = []
        for i in range(1, 21):
            ing = m.get(f"strIngredient{i}")
            med = m.get(f"strMeasure{i}")
            if ing and ing.strip():
                ingredientes.append({"nombre": ing, "cantidad": med or ""})
        receta = {
            "id": m["idMeal"],
            "nombre": m["strMeal"],
            "imagen": m["strMealThumb"],
            "categoria": m.get("strCategory", ""),
            "area": m.get("strArea", ""),
            "instrucciones": m.get("strInstructions", ""),
            "ingredientes": ingredientes,
            "youtube": m.get("strYoutube", "")
        }
        return jsonify(receta)
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/ping", methods=["GET"])
def ping():
    return jsonify({"status": "ok"})


if __name__ == "__main__":
    with app.app_context():
        db.create_all()
    app.run(host="0.0.0.0", port=5000, debug=True)

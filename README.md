<div align="center">

<img src="app/src/main/res/drawable/logo.png" alt="ConneX" width="120" />

# ConneX

**Encontrar trabajo debería ser tan fácil como deslizar el dedo.**

App Android que conecta trabajadores y empresas con la mecánica del *swipe*:
desliza a la derecha si te interesa, a la izquierda si no. Cuando los dos dicen que sí, hay **match**.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Android](https://img.shields.io/badge/Android%2010+-3DDC84?style=for-the-badge&logo=android&logoColor=white)

*Proyecto final del CFGS de Desarrollo de Aplicaciones Multiplataforma (DAM)*

</div>

---

## ✨ Qué hace

| 👷 Para el trabajador | 🏢 Para la empresa |
|---|---|
| Registro con correo o con Google | Registro con validación de CIF (formato y que no esté repetido) |
| Perfil con sus datos y foto | Perfil de empresa con sus ofertas publicadas |
| Filtros por sector, provincia, modalidad, tipo de contrato y salario | Publicar ofertas con validación de cada campo |
| Deslizar ofertas: ❤️ me interesa · ✖️ paso | Deslizar candidatos filtrados |
| Lista de matches | Lista de matches |

## 🎨 Detalles de la interfaz

- Tarjetas que **giran y siguen al dedo** al arrastrarlas, con sellos de *LIKE* / *NOPE*.
- Formularios con errores visibles junto a cada campo.
- Animaciones Lottie al completar el registro y al publicar una oferta.

## 🛠️ Tecnología

| Capa | Herramientas |
|---|---|
| **Lenguaje** | Kotlin + Coroutines |
| **Interfaz** | Jetpack Compose · Material 3 · Navigation Compose · Coil · Lottie |
| **Arquitectura** | MVVM: una pantalla, un `ViewModel` y un repositorio para los datos |
| **Backend** | Firebase Authentication (correo y Google) · Cloud Firestore · Firebase Storage |

```
app/src/main/java/com/example/connex_jetpack/
├── auth/          → inicio de sesión con Google
├── navigation/    → grafo de navegación entre pantallas
├── repository/    → acceso a Firestore (ofertas, candidatos, matches)
├── viewmodel/     → estado y lógica de cada pantalla
└── ui/
    ├── components/  → tarjetas de swipe, filtros, barra inferior…
    ├── screens/     → pantallas de swipe, matches, ofertas y filtros
    └── theme/       → colores, tipografía, login, registro y perfiles
```

## 🚀 Probarla

1. Clona el repositorio y ábrelo con **Android Studio**.
2. Sustituye `app/google-services.json` por el de tu propio proyecto de Firebase (con Authentication, Firestore y Storage activados).
3. Ejecuta en un emulador o móvil con **Android 10 o superior**.

---

<div align="center">

Hecho por **Oscar Gómez** · [LinkedIn](https://www.linkedin.com/in/osgomezoliver/) · [GitHub](https://github.com/KibberDev)

</div>

Poniżej gotowy `README.md` po angielsku, odpowiedni do umieszczenia na GitHubie. Uwzględnia aplikację Java Swing, Apache PDFBox, trzy tryby jakości, obsługę GUI i CLI, Maven oraz tworzenie wersji `.exe` przez `jpackage`.

# PDF Converter

A lightweight Java desktop application that converts multiple images from a directory into a single multi-page PDF document.

PDF Converter provides both a graphical user interface (GUI) and a command-line interface (CLI), allowing users to convert images quickly and choose the desired balance between image quality and PDF file size.

## Features

- Convert multiple images into a single PDF document.
- Support for the following image formats:
  - JPEG / JPG
  - PNG
  - BMP
  - GIF
- Automatically sort images by filename using natural sorting.
- Automatically adjust page orientation based on image dimensions.
- A4 page format with margins.
- Three image quality presets:
  - **Original** – preserves the original image resolution and avoids JPEG recompression.
  - **Standard** – resizes images to 200 DPI and uses 85% JPEG quality.
  - **Maximum** – resizes images to 120 DPI and uses 70% JPEG quality.
- Graphical user interface built with Java Swing.
- Command-line support for automation and batch processing.
- Generate standalone Windows application packages using `jpackage`.

## Requirements

To build the project from source:

- Java Development Kit (JDK) 21 or later
- Apache Maven

To create a standalone Windows application:

- JDK 21 or later with `jpackage` available in PATH
- Windows operating system

## Building from Source

Clone the repository:

```
git clone https://github.com/YOUR_USERNAME/PDFConverter.git
cd PDFConverter
```

Build the project using Maven:

```
mvn clean package
```

The executable JAR will be generated at:

```
target/PDFConverter.jar
```

## Usage

### Graphical User Interface

Start the application without arguments:

```
java -jar target/PDFConverter.jar
```

Select an input directory, choose the desired quality preset, and start the conversion.

### Command-Line Interface

The application can also be used directly from the terminal.

**Syntax:**

```
java -jar PDFConverter.jar <input-directory> <quality> [output-file]
```

**Arguments:**

| Argument          | Description                                                                    |
| ----------------- | ------------------------------------------------------------------------------ |
| `input-directory` | Directory containing images to convert.                                        |
| `quality`         | Image quality preset: `original`, `standard`, or `maximum`.                    |
| `output-file`     | Optional output PDF path. Defaults to `output.pdf` inside the input directory. |

**Examples:**

Convert images using the original quality preset:

```
java -jar PDFConverter.jar "C:\Images" original
```

Convert images using standard quality:

```
java -jar PDFConverter.jar "C:\Images" standard
```

Convert images using maximum compression:

```
java -jar PDFConverter.jar "C:\Images" maximum
```

Specify a custom output file:

```
java -jar PDFConverter.jar "C:\Images" standard "C:\Output\result.pdf"
```

## Quality Presets

| Preset   | Resolution | JPEG Quality     | Description                                                       |
| -------- | ---------- | ---------------- | ----------------------------------------------------------------- |
| Original | Original   | No recompression | Preserves original resolution and avoids JPEG recompression.      |
| Standard | 200 DPI    | 85%              | Balanced image quality and file size.                             |
| Maximum  | 120 DPI    | 70%              | Smaller PDF files with reduced image resolution and JPEG quality. |

**Note:** JPEG images are embedded without recompression in Original mode. In Standard and Maximum modes, JPEG images are resized and recompressed. Other supported formats are embedded using lossless image encoding, although their resolution may be reduced in Standard and Maximum modes.

## Creating a Windows Application (.exe)

The project can be packaged as a standalone Windows application using `jpackage`.

Run the provided build script:

```
build-exe.bat
```

The generated application will be available in:

```
dist/PDFConverter/
```

Run:

```
dist/PDFConverter/PDFConverter.exe
```

Copy the entire `PDFConverter` directory when distributing the application. Do not copy only the `.exe` file, because it requires the accompanying runtime and application files.

## Technologies Used

- **Java 21** – application development.
- **Java Swing** – graphical user interface.
- **Apache PDFBox 3.0.6** – PDF document creation and image embedding.
- **Maven** – dependency management and project build.
- **jpackage** – standalone application packaging.

## Project Structure

```
PDFConverter/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── pdfconverter/
│                   ├── PDFConverter.java
│                   └── HelperMethods.java
├── pom.xml
├── build-exe.bat
└── README.md
```

*Adjust the package directory above if your source code uses a different package name.*

## License

This project is available under the MIT License.

See the `LICENSE` file for details.

**Przed publikacją na GitHubie:** podmień `YOUR_USERNAME` na nazwę użytkownika GitHub i dodaj plik `LICENSE`, jeśli faktycznie chcesz udostępniać projekt na licencji MIT. Upewnij się też, że opis trybów jakości odpowiada aktualnej implementacji.

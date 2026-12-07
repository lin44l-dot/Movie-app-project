package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File
import java.io.FileNotFoundException

/**
 * An XML serializer implementation using the Jackson XML dataformat library.
 * Handles writing objects to a file as XML and reading them back.
 *
 * @property file The target file where XML data is read from or written to.
 */
class XMLSerializer(private val file: File) : Serializer {

    // Configure the Jackson XmlMapper with Kotlin module support for data classes, etc.
    private val mapper = XmlMapper.builder()
        .addModule(kotlinModule())
        .build()

    /**
     * Writes an object to the file in a pretty-printed XML format.
     * Automatically creates parent directories if they do not exist.
     *
     * @param obj The object to serialize and save.
     */
    override fun write(obj: Any?) {
        // Ensure parent directories exist before attempting to write the file
        file.absoluteFile.parentFile?.mkdirs()

        // Serialize the object and write it to the file with pretty printing
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads and deserializes XML from the file into the specified class type.
     *
     * @param classType The class of the object to return.
     * @return The deserialized object of type T.
     * @throws FileNotFoundException if the target file does not exist.
     */
    override fun <T> read(classType: Class<T>): T {
        // Check if the file exists before attempting to read
        if (!file.exists()) {
            throw FileNotFoundException("${file.absolutePath} does not exist - save first")
        }

        // Read the XML file and convert it into the requested class type
        return mapper.readValue(file, classType)
    }
}
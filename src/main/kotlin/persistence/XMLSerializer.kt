package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File
import java.io.FileNotFoundException

class XMLSerializer(private val file: File) : Serializer {

    private val mapper = XmlMapper.builder()
        .addModule(kotlinModule())
        .build()

    override fun write(obj: Any?) {
        file.absoluteFile.parentFile?.mkdirs()
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    override fun <T> read(classType: Class<T>): T {
        if (!file.exists()) {
            throw FileNotFoundException("${file.absolutePath} does not exist - save first")
        }
        return mapper.readValue(file, classType)
    }
}

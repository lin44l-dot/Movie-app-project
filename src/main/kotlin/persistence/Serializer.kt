package persistence

/**
 * A generic interface defining methods for serializing and deserializing objects.
 */
interface Serializer {

    /**
     * Serializes and writes an object to the underlying destination.
     *
     * @param obj The object to write, which may be null.
     */
    fun write(obj: Any?)

    /**
     * Reads and deserializes data from the underlying source into the specified class type.
     *
     * @param classType The [Class] representing the type of object to return.
     * @param T The target type parameter.
     * @return The deserialized object of type [T].
     */
    fun <T> read(classType: Class<T>): T
}
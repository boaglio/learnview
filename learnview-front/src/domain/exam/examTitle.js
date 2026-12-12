// "JavaBasics" -> "Java Basics"; codes like "1Z0-819" stay as they are
export default function examTitle(name) {
    return (name || '').replace(/([a-z])([A-Z])/g, '$1 $2');
}

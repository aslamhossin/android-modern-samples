import java.nio.file.Files
fun main() {
    val dir = Files.createTempDirectory("sessions").toFile()
    try {
        val a = SessionFiles(dir)
        val b = SessionFiles(dir)
        fun put(id:String, n:Int) = a.write(id, byteArrayOf(n.toByte()))
        put(".tmp_abc", 1)
        put("abc", 2)
        put("abc", 3)
        val stale = dir.resolve("write-42.pending").apply { createNewFile() }
        b.sweep()
        check(!stale.exists() && b.read(".tmp_abc")!!.single().toInt()==1)
        check(a.read("abc")!!.single().toInt()==3)
        listOf("", ".", "..", "../bad","a/b","a".repeat(129)).forEach {
            check(runCatching { put(it,0) }.exceptionOrNull() is IllegalArgumentException)
        }
        val pool = java.util.concurrent.Executors.newFixedThreadPool(4)
        try {
            (1..40).map { n -> pool.submit {
                if(n%2==0) b.sweep() else put("abc",n)
            }}.forEach { it.get() }
        } finally { pool.shutdown() }
        check(b.read("abc")!!.size==1)
        a.delete("abc")
        check(a.read("abc")==null && b.read(".tmp_abc")!=null)
        val bad = dir.resolve("bad.session").apply { mkdir() }
        check(runCatching { b.clear() }.exceptionOrNull() is java.io.IOException)
        check(bad.delete())
        put("abc", 7)
        a.clear()
        check(dir.listFiles()!!.isEmpty())
        println("PASS collision, overwrite, sweep, validation, concurrency, delete, cleanup failure, clear")
    } finally { dir.deleteRecursively() }
}

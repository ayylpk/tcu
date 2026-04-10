import java.io.File;

public class file {
    private String name;
    private File file;
    private String key;


    public file() {
    }

    public file(String name, File file, String key) {
        this.name = name;
        this.file = file;
        this.key = key;
    }

    /**
     * 获取
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * 设置
     * @param name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取
     * @return file
     */
    public File getFile() {
        return file;
    }

    /**
     * 设置
     * @param file
     */
    public void setFile(File file) {
        this.file = file;
    }

    /**
     * 获取
     * @return key
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置
     * @param key
     */
    public void setKey(String key) {
        this.key = key;
    }

    public String toString() {
        return "file{name = " + name + ", file = " + file + ", key = " + key + "}";
    }
}

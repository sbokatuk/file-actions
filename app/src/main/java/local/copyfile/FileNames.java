package local.copyfile;
final class FileNames {
    static String sanitize(String name) {
        if (name == null) return "file";
name = name.replaceAll("[\\\\/\\p{Cntrl}]","_"); if(name.isEmpty() || name.equals(".") || name.equals("..")) name="file";
        return name;
    }
}

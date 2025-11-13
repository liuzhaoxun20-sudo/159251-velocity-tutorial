package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;

public class PrintInvitations {

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // 1. 用 XMLDecoder 读取 friends.xml，得到 List<Person>
        List<Person> people;
        try (XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream("friends.xml")))) {

            Object obj = decoder.readObject();
            people = (List<Person>) obj;

        } catch (FileNotFoundException e) {
            System.err.println("找不到 friends.xml 文件，请确认它和 pom.xml 在同一层目录。");
            e.printStackTrace();
            return;
        } catch (Exception e) {
            System.err.println("读取 friends.xml 失败。");
            e.printStackTrace();
            return;
        }

        // 2. 配置 VelocityEngine，从 classpath 中加载模板
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty("resource.loader", "class");
        ve.setProperty("class.resource.loader.class", ClasspathResourceLoader.class.getName());

        try {
            ve.init();
        } catch (Exception e) {
            System.err.println("初始化 VelocityEngine 失败。");
            e.printStackTrace();
            return;
        }

        // 3. 加载模板文件 templates/invitation.vm（在 src/main/resources/templates 下）
        Template template;
        try {
            template = ve.getTemplate("templates/invitation.vm", "UTF-8");
        } catch (Exception e) {
            System.err.println("加载模板 templates/invitation.vm 失败，请检查目录/文件名。");
            e.printStackTrace();
            return;
        }

        // 4. 循环每个 Person，渲染模板并写入 invitations.txt
        try (Writer writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("invitations.txt"), "UTF-8"))) {

            for (Person p : people) {
                VelocityContext context = new VelocityContext();
                context.put("person", p);  // 对应模板里的 $person

                template.merge(context, writer);
                writer.write(System.lineSeparator()); // 每个邀请后再加一个空行
            }

            System.out.println("邀请函已生成到 invitations.txt");

        } catch (IOException e) {
            System.err.println("写入 invitations.txt 失败。");
            e.printStackTrace();
        }
    }
}

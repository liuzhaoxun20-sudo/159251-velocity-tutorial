package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;

public class PrintInvitationsHtml {

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // 1. 读取 friends.xml
        List<Person> people;
        try (XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream("friends.xml")))) {

            Object obj = decoder.readObject();
            people = (List<Person>) obj;

        } catch (Exception e) {
            System.err.println("读取 friends.xml 出错");
            e.printStackTrace();
            return;
        }

        // 2. 配置 Velocity
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty("resource.loader", "class");
        ve.setProperty("class.resource.loader.class", ClasspathResourceLoader.class.getName());
        ve.init();

        // 3. 读取 HTML 模板
        Template template = ve.getTemplate("templates/invitationHtml.vm", "UTF-8");

        // 4. 输出到 invitations.html
        try (Writer writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("invitations.html"), "UTF-8"))) {

            for (Person p : people) {
                VelocityContext context = new VelocityContext();
                context.put("person", p);

                template.merge(context, writer);
                writer.write(System.lineSeparator());
            }

            System.out.println("HTML 邀请函已生成到 invitations.html");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

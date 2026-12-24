import groovy.xml.StreamingMarkupBuilder
import groovy.xml.XmlUtil
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

class GenerateComponentXmlDescriptor extends DefaultTask {

    // BCP 47 language tags, e.g. {@code en-US}.
    @Input
    final ListProperty<String> locales = project.objects.listProperty(String)
            .convention([project.name - 'marytts-lang-'])

    @Input
    final Property<String> version = project.objects.property(String)
            .convention(project.version)

    @OutputDirectory
    final DirectoryProperty destinationDir = project.objects.directoryProperty()
            .convention(project.layout.buildDirectory.dir('componentXml'))

    @TaskAction
    void generate() {
        locales.get().each { localeStr ->
            def locale = new Locale.Builder().setLanguageTag(localeStr).build()
            def xmlFile = destinationDir.file("marytts-lang-$locale-${version.get()}-component.xml").get().asFile
            def xmlStr = new StreamingMarkupBuilder().bind {
                'marytts-install'(xmlns: 'http://mary.dfki.de/installer') {
                    language(locale: "$locale", name: locale.toLanguageTag(), version: version.get()) {
                        delegate.description("${locale.getDisplayName(Locale.US)} language component")
                        license(href: 'http://www.gnu.org/licenses/lgpl-3.0-standalone.html')
                        'package'(filename: "marytts-lang-$locale-${version.get()}.zip", md5sum: 'dummy', size: 0)
                    }
                }
            }
            xmlFile.text = XmlUtil.serialize(xmlStr)
        }
    }
}

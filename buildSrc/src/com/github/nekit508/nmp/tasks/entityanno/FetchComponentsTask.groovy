package com.github.nekit508.nmp.tasks.entityanno

import com.github.nekit508.nmp.lib.Utils
import com.github.nekit508.nmp.extensions.NMPluginEntityAnnoExtension
import org.gradle.api.DefaultTask
import org.gradle.api.artifacts.Configuration
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DeleteSpec
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileCopyDetails
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.RelativePath
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

import javax.inject.Inject
import java.util.zip.ZipFile

abstract class FetchComponentsTask extends DefaultTask {
    @Internal
    NMPluginEntityAnnoExtension ext

    @OutputDirectory
    final DirectoryProperty fetchedCompsDir

    @Input
    final Property<String> fetchedCompsPackage
    @Input
    final Property<String> fetchCompsVersion

    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    final ConfigurableFileCollection componentsFiles

    protected Configuration componentsDep

    @Inject
    FetchComponentsTask(NMPluginEntityAnnoExtension ext) {
        group = "nmpea"
        this.ext = ext

        var factory = project.objects

        fetchedCompsDir = factory.directoryProperty()
        fetchCompsVersion = factory.property String
        fetchedCompsPackage = factory.property String
        componentsFiles = factory.fileCollection()

        configure {
            fetchCompsVersion.set ext.core.mindustryVersion
            fetchedCompsDir.set ext.fetchedCompsDir
            fetchedCompsPackage.set ext.fetchedCompsPackage

            ext.nmp.configuration {
                fetchCompsVersion.finalizeValue()
                componentsDep = project.configurations.detachedConfiguration project.dependencies.create(ext.nmp.mindustryDependency(fetchCompsVersion.get()))
                componentsDep.setTransitive false
                componentsFiles.from componentsDep
            }
        }
    }

    @Inject
    abstract FileSystemOperations getFileSystemOperations();

    @TaskAction
    void fetch() {
        ext.nmp.finalizeProperty fetchedCompsPackage, fetchedCompsDir

        var packagee = fetchedCompsPackage.get()
        var dir = new File(fetchedCompsDir.get().asFile, packagee.replace('.', "/"))
        var comps = new HashSet()

        dir.mkdirs()

        logger.lifecycle "Processing components"

        new ZipFile(componentsFiles.singleFile).withCloseable { zip ->
            zip.entries().each { entry ->
                if (!entry.directory && entry.name.startsWith("mindustry/entities/comp") && entry.name.endsWith(".java")) {
                    var name = entry.name.substring(entry.name.lastIndexOf("/") + 1)
                    comps.add name
                    new File(dir, name).setText(
                            zip.getInputStream(entry).text
                                    .replace("mindustry.entities.comp", packagee)
                                    .replace("mindustry.annotations.Annotations.*", "ent.anno.Annotations.*")
                                    .replaceAll("@Component\\((base = true|.)+\\)\n*", "@EntityComponent(base = true, vanilla = true)\n")
                                    .replaceAll("@Component\n*", "@EntityComponent(vanilla = true)\n")
                                    .replaceAll("@BaseComponent\n*", "@EntityBaseComponent\n")
                                    .replaceAll("@CallSuper\n*", "")
                                    .replaceAll("@Final\n*", "")
                                    .replaceAll("@EntityDef\\(*.*\\)*\n*", ""),
                            "UTF-8"
                    )
                }
            }
        }

        dir.eachFile { file ->
            if (!comps.contains(file.name))
                fileSystemOperations.delete { spec -> spec.delete file }
        }


        logger.lifecycle "Processed components"
    }
}

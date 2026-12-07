package eu.glasskube.operator.apps.metabase.dependent

import eu.glasskube.operator.apps.metabase.Metabase
import eu.glasskube.operator.apps.metabase.MetabaseReconciler
import eu.glasskube.operator.generic.dependent.backups.DependentVeleroBackupStorageLocation
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = MetabaseReconciler.SELECTOR))
class MetabaseVeleroBackupStorageLocation : DependentVeleroBackupStorageLocation<Metabase>()

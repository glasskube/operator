package eu.glasskube.operator.apps.nextcloud.dependent

import eu.glasskube.operator.apps.nextcloud.Nextcloud
import eu.glasskube.operator.generic.dependent.redis.RedisService
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent
class NextcloudRedisService : RedisService<Nextcloud>() {
    override val redisNameMapper = Nextcloud.Redis
}

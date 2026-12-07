package eu.glasskube.operator.apps.gitea.dependent

import eu.glasskube.operator.apps.gitea.Gitea
import eu.glasskube.operator.generic.dependent.redis.RedisService
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent
class GiteaRedisService : RedisService<Gitea>() {
    override val redisNameMapper = Gitea.Redis
}

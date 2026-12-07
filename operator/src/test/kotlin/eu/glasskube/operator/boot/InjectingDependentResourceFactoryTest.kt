package eu.glasskube.operator.boot

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class InjectingDependentResourceFactoryTest {
    class Service
    class OtherService
    class NoArgs
    class WithService(val service: Service, val otherService: OtherService)
    class WithMissingService(val value: StringBuilder)

    private val service = Service()
    private val otherService = OtherService()
    private val factory = InjectingDependentResourceFactory(service, otherService)

    @Test
    fun `creates instance without constructor parameters`() {
        assertEquals(NoArgs::class.java, factory.newInstance(NoArgs::class.java).javaClass)
    }

    @Test
    fun `passes services matched by type`() {
        val instance = factory.newInstance(WithService::class.java)
        assertSame(service, instance.service)
        assertSame(otherService, instance.otherService)
    }

    @Test
    fun `fails for unknown constructor parameter`() {
        assertThrows<IllegalStateException> { factory.newInstance(WithMissingService::class.java) }
    }
}

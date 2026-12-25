package org.jetlinks.marketplace.spi;

import org.jetlinks.core.monitor.Monitor;
import org.jetlinks.marketplace.CapabilityInstallRequest;
import org.jetlinks.marketplace.CapabilityPackage;
import org.jetlinks.marketplace.InstalledResource;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 能力提供者 SPI
 *
 * @author zhouhao
 * @see CapabilityProviders
 * @since 2.12
 */
public interface CapabilityProvider {

    /**
     * ID
     */
    String getId();

    /**
     * 名称
     */
    String getName();

    /**
     * 解析资源对应的资产类型.
     *
     * <p>资源类型是能力市场内部的资源标识，不一定等于平台资产类型。默认直接返回资源类型。
     * 返回 {@link Mono#empty()} 表示未解析到资产类型，调用方可按自身规则回退处理。</p>
     *
     * @param resourceType 能力 Provider 暴露的资源类型，可能为空
     * @return 资产类型 ID；未解析到资产类型时返回空 Mono。实现不得返回 {@code null}
     * @since 2.12
     */
    default Mono<String> resolveAssetType(String resourceType) {
        return Mono.justOrEmpty(resourceType);
    }

    /**
     * 安装能力.
     *
     * <p>返回结果表示本次安装目标范围内最终应保留的完整资源集合，而不是仅包含实际发生变更的增量集合。
     * 安装编排会删除{@link CapabilityContext#loadInstallResources()}返回的旧资源绑定，再使用本方法返回结果重建绑定。
     * 因资产权限、配置或业务判断未更新的旧资源也必须返回；漏返将被视为移除对应安装绑定。
     * 如声明了 {@link #postCommitResourceTypes()}，本方法只负责其余基础资源的安装和保留。</p>
     *
     * @param context 安装上下文
     * @return 本次目标范围内最终保留的完整安装资源集合
     */
    Flux<InstalledResource> install(CapabilityContext context);


    /** 需要等基础资源与基础安装记录提交后再安装的资源类型，默认无。 */
    default Set<String> postCommitResourceTypes() {
        return Set.of();
    }

    /**
     * 安装需读取已提交基础资源的附属资源。仅能返回 {@link #postCommitResourceTypes()} 声明的类型，
     * 返回值完整替换安装目标范围内这些类型的旧记录；不更新的旧记录也应返回。
     * 第一阶段失败时不调用此方法，本阶段失败时不回滚已提交的基础安装或删除旧附属资源记录。
     *
     * @param context 原安装上下文（包含安装前的旧资源）
     * @param installed 基础阶段已提交的安装资源
     */
    default Flux<InstalledResource> installAfterCommit(CapabilityContext context, List<InstalledResource> installed) {
        return Flux.empty();
    }

    interface CapabilityContext {

        /**
         * 加载本次安装或升级目标范围内的旧资源.
         *
         * <p>各安装阶段的返回结果将完整替换对应类型的旧资源绑定。
         * Provider 只更新其中部分资源时，必须将未更新资源原样合并到所属阶段的返回结果。</p>
         *
         * @return 本次目标范围内的旧资源
         */
        Flux<InstalledResource> loadInstallResources();

        /**
         * 加载当前安装包依赖能力的已安装资源.
         *
         * @return InstalledResource
         */
        default Flux<InstalledResource> loadDependencyResources() {
            return Flux.empty();
        }

        /**
         * 按资源类型加载当前安装包依赖能力的已安装资源.
         *
         * @param type 资源类型
         * @return InstalledResource
         */
        default Flux<InstalledResource> loadDependencyResources(String type) {
            return loadDependencyResources()
                .filter(resource -> type.equals(resource.getType()));
        }

        /**
         * 获取安装包
         *
         * @return 安装包
         */
        CapabilityPackage pkg();

        /**
         * 监控对象,用于打印日志等操作
         */
        Monitor monitor();

        Map<String,Object> configuration();

        default CapabilityInstallRequest request() {
            return CapabilityInstallRequest.ofConfiguration(configuration());
        }
    }
}

package org.jetlinks.marketplace;

import lombok.Getter;
import lombok.Setter;
import org.jetlinks.marketplace.enums.CapabilityUseCondition;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 能力信息.
 *
 * @author zhouhao
 * @since 2.12
 */
@Getter
@Setter
public class CapabilityInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String code;
    private String name;
    /** 能力提供商，对应 {@link org.jetlinks.marketplace.spi.CapabilityProvider#getId()} */
    private String provider;

    private String currentVersion;
    private String description;
    private String document;
    private String author;
    private String icon;
    private String domain;
    private List<CapabilityTagInfo> tags;
    private boolean available = true;
    private CapabilityUseCondition useCondition;

    private String classifier;
    private List<CapabilityDependency> dependencies;
    private Map<String, CapabilityInstallRequest> dependenciesInstallRequest;

    private Map<String, Object> metadata;

    private String creatorId;
    private String creatorName;
    private Long createTime;
    private String modifierId;
    private String modifierName;
    private Long modifyTime;
}

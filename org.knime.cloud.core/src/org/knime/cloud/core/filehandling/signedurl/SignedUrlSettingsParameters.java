/*
 * ------------------------------------------------------------------------
 *
 *  Copyright by KNIME AG, Zurich, Switzerland
 *  Website: http://www.knime.com; Email: contact@knime.com
 *
 *  This program is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License, Version 3, as
 *  published by the Free Software Foundation.
 *
 *  This program is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, see <http://www.gnu.org/licenses>.
 *
 *  Additional permission under GNU GPL version 3 section 7:
 *
 *  KNIME interoperates with ECLIPSE solely via ECLIPSE's plug-in APIs.
 *  Hence, KNIME and ECLIPSE are both independent programs and are not
 *  derived from each other. Should, however, the interpretation of the
 *  GNU GPL Version 3 ("License") under any applicable laws result in
 *  KNIME and ECLIPSE being a combined program, KNIME AG herewith grants
 *  you the additional permission to use and propagate KNIME together with
 *  ECLIPSE with only the license terms in place for ECLIPSE applying to
 *  ECLIPSE and the GNU GPL Version 3 applying for KNIME, provided the
 *  license terms of ECLIPSE themselves allow for the respective use and
 *  propagation of ECLIPSE together with KNIME.
 *
 *  Additional permission relating to nodes for KNIME that extend the Node
 *  Extension (and in particular that are based on subclasses of NodeModel,
 *  NodeDialog, and NodeView) and that only interoperate with KNIME through
 *  standard APIs ("Nodes"):
 *  Nodes are deemed to be separate and independent programs and to not be
 *  covered works.  Notwithstanding anything to the contrary in the
 *  License, the License does not apply to Nodes, you are not required to
 *  license Nodes under the License, and you are granted a license to
 *  prepare and propagate Nodes, in each case even if such Nodes are
 *  propagated with or for interoperation with KNIME.  The owner of a Node
 *  may freely choose the license terms applicable to such Node, including
 *  when such Node is propagated with or for interoperation with KNIME.
 * ------------------------------------------------------------------------
 */
package org.knime.cloud.core.filehandling.signedurl;

import java.time.ZonedDateTime;

import org.knime.core.webui.node.dialog.defaultdialog.setting.interval.TimeInterval;
import org.knime.node.parameters.Widget;
import org.knime.node.parameters.persistence.Persist;
import org.knime.node.parameters.updates.Effect;
import org.knime.node.parameters.updates.Effect.EffectType;
import org.knime.node.parameters.updates.EffectPredicate;
import org.knime.node.parameters.updates.EffectPredicateProvider;
import org.knime.node.parameters.updates.ParameterReference;
import org.knime.node.parameters.updates.ValueReference;
import org.knime.node.parameters.widget.choices.Label;
import org.knime.node.parameters.widget.choices.ValueSwitchWidget;
import org.knime.filehandling.utility.nodes.pathtouri.api.DynamicExporterSettings;

/**
 * WebUI-compatible parameters for {@link SignedUrlConfig}. Backwards-compatible with the legacy persistence format used
 * by {@code SettingsModelString}, {@code SettingsModelDuration}, and {@code SettingsModelDateTime}.
 *
 * @author Paul Bärnreuther
 * @since 5.12
 */
@SuppressWarnings("restriction")
public final class SignedUrlSettingsParameters implements DynamicExporterSettings {

    enum ExpirationModeParam {
            @Label(value = "Expires after duration",
                description = "The signed URL will expire after the specified duration has passed.")
            DURATION, //

            @Label(value = "Expires on date",
                description = "The signed URL will expire on the specified date and time.")
            DATE;
    }

    static final class ExpirationModeRef implements ParameterReference<ExpirationModeParam> {
    }

    static final class IsDurationMode implements EffectPredicateProvider {
        @Override
        public EffectPredicate init(final PredicateInitializer i) {
            return i.getEnum(ExpirationModeRef.class).isOneOf(ExpirationModeParam.DURATION);
        }
    }

    static final class IsDateMode implements EffectPredicateProvider {
        @Override
        public EffectPredicate init(final PredicateInitializer i) {
            return i.getEnum(ExpirationModeRef.class).isOneOf(ExpirationModeParam.DATE);
        }
    }

    @Widget(title = "Expiration Mode", description = "Decide for a way to determine when the signed URL should expire.")
    @Persist(configKey = "expiration_mode")
    @ValueSwitchWidget
    @ValueReference(ExpirationModeRef.class)
    ExpirationModeParam m_expirationMode = ExpirationModeParam.DURATION;

    @Widget(title = "Expiration Duration", description = "The duration after which the signed URL should expire.")
    @Persist(configKey = "expiration_duration")
    @Effect(predicate = IsDurationMode.class, type = EffectType.SHOW)
    TimeInterval m_expirationDuration = TimeInterval.of(1, 0, 0, 0);

    @Widget(title = "Expiration date & time & zone",
        description = "The zoned date and time when the signed URL should expire.")
    @Persist(configKey = "expiration_datetime")
    @Effect(predicate = IsDateMode.class, type = EffectType.SHOW)
    ZonedDateTime m_expirationDatetime = ZonedDateTime.now().plusHours(1);

    SignedUrlSettingsParameters() {
    }
}

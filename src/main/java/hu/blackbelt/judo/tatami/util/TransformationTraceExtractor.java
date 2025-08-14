package hu.blackbelt.judo.tatami.util;

/*-
 * #%L
 * Judo :: Tatami :: Util
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.judo.tatami.core.TransformationTraceLoader;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.URIHandler;
import org.eclipse.epsilon.etl.EtlModule;
import org.eclipse.epsilon.etl.trace.TransformationTrace;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This utility class helps to manage model transformation traces. By default Epsilon trace can be used, but to trace
 * map possible add extra entites by code.
 *
 * The trace meta model is a pseudo meta model which are created on the fly with the structure below.
 * It is an model entries which represents the URI's of source and target map. THe model contains trace entries which
 * have one source {@link URI} and several target {@link URI}. The {@link URI} are represented as {@link String}.
 * The {@link URI} based on the source and target {@link URI}, so to be able to resolve the trace later the resource
 * have to be available with the same {@link URI}.
 *
 * <pre>
 * {@code
 * <?xml version="1.0" encoding="UTF-8"?>
 * <ecore:EPackage xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
 *     xmlns:ecore="http://www.eclipse.org/emf/2002/Ecore" name="trace" nsURI="http:///www.blackbelt.hu/meta/trasformation/trace/psm2asm"
 *     nsPrefix="trace">
 *   <eClassifiers xsi:type="ecore:EClass" name="Trace">
 *     <eStructuralFeatures xsi:type="ecore:EAttribute" name="sourceUri" eType="ecore:EDataType http://www.eclipse.org/emf/2002/Ecore#//EString"/>
 *     <eStructuralFeatures xsi:type="ecore:EAttribute" name="targetUri" upperBound="-1"
 *         eType="ecore:EDataType http://www.eclipse.org/emf/2002/Ecore#//EString"/>
 *   </eClassifiers>
 * </ecore:EPackage>
 * }
 * </pre>
 *
 * Example of trace model:
 *
 * <pre>
 * {@code
 *    <?xml version="1.0" encoding="ASCII"?>
 *    <xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI"
 *        xmlns:trace="http:///www.blackbelt.hu/meta/trasformation/trace/psm2asm">
 *        <trace:Trace sourceUri="psm:northwind#_w9fJgCVuEemLpvUY7MQgng">
 *            <targetUri>asm:northwind#_a-XSZLbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-aVsLbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-cx8LbPEemHPoxuB2rK2w</targetUri>
 *        </trace:Trace>
 *        <trace:Trace sourceUri="psm:northwind#_cg0_UIFIEemFzY3ZWApzVQ">
 *            <targetUri>asm:northwind#_a-BUI7bPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-CiSLbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-EXc7bPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-E-h7bPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-Gzs7bPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-Io4LbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-J3ArbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-LFIbbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-MTQrbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-Ry07bPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-TA8bbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-bj2rbPEemHPoxuB2rK2w</targetUri>
 *            <targetUri>asm:northwind#_a-dZB7bPEemHPoxuB2rK2w</targetUri>
 *        </trace:Trace>
 * }
 * </pre>
 *
 * So to resolve map have to be one or more {@link ResourceSet} presented which contains {@link Resource}
 * with asm:northwind  and psm:northwind {@link URI}. If there is no {@link URI} with that {@link URIHandler} can
 * be used for resolve.
 */
@Slf4j
public class TransformationTraceExtractor {

    /**
     * Resolves trace:Trace entries from trace model and source / target model. THe model contains one source
     * {@link URI} and several target {@link URI}. This mehod returns the resolved object map,
     * where the key is a source {@link EObject} instance, the value is a {@link List} of target {@link EObject}
     * instances.
     * @param traceEntries the trace model trace:Trace entries.
     * @param resourcesToResolve the {@link ResourceSet} instances which used to resolve URI's
     * @return trace {@link EObject} map
     */
    @SuppressWarnings("unchecked")
    public static Map<EObject, List<EObject>> resolveTransformationTraceAsEObjectMap(List<EObject> traceEntries, List<ResourceSet> resourcesToResolve) {
        return TransformationTraceLoader.resolveTransformationTraceAsEObjectMap(traceEntries, resourcesToResolve);
    }


    /**
     * Get list of trace:Trace entries from an Epsilon {@link EtlExecutionContext} which contains information
     * about a model to model transformation.
     *
     * @param nameSpace the logical name of trace. Its a postfix for NSUri too.
     * @param etlExecutionContext the {@link EtlExecutionContext} which represents a transformation execution.
     * @return List of trace:Trace EObjects which contain source : targets mapping
     */
    public static List<EObject> getTransformationTraceFromEtlExecutionContext(String nameSpace, EtlExecutionContext etlExecutionContext) {
        return getTransformationTraceFromEtlExecutionContext(nameSpace, getTraceEObjectMapFromEtlExecutionContext(etlExecutionContext));
    }

    /**
     * Get flattened EObject trace map from Epsilon {@link EtlExecutionContext}.
     * @param etlExecutionContext the {@link EtlExecutionContext} which represents a transformation execution.
     * @return trace {@link EObject} map
     */
    @SuppressWarnings("WeakerAccess")
    public static Map<EObject, List<EObject>> getTraceEObjectMapFromEtlExecutionContext(EtlExecutionContext etlExecutionContext) {
        try {
            TransformationTrace transformationTrace = ((EtlModule) etlExecutionContext
                    .getModule(ImmutableMap.of()))
                    .getContext()
                    .getTransformationTrace();

            return transformationTrace.getTransformations().stream()
                    .filter(tr -> tr.getSource() instanceof EObject)
                    .collect(Collectors.toMap(
                            tr -> (EObject) tr.getSource(),
                            tr -> tr.getTargets().stream()
                                    .filter(EObject.class :: isInstance)
                                    .map(EObject.class :: cast)
                                    .collect(Collectors.toList()),
                            (ls1, ls2) -> Stream.concat(ls1.stream(), ls2.stream()).collect(Collectors.toList())));
        } catch (ScriptExecutionException ignore) {
            // Never happening in this context
            throw new IllegalStateException("It is a serious bug. In theory it can never happen.");
        }
    }

    /**
     * Get list of trace:Trace entries for trace {@link EObject} map. This utils converts physical {@link EObject}
     * mao to {@link URI} trace entries based on the {@link EObject} 's  {@link Resource} {@link URI},
     *
     * @param nameSpace the URI postfix for used schema
     * @param traceEObjectMap the source and target {@link EObject} mao
     * @return trace:Trace {@link EObject} entries.
     */
    public static List<EObject> getTransformationTraceFromEtlExecutionContext(String nameSpace, Map<EObject, List<EObject>> traceEObjectMap) {
        return TransformationTraceLoader.getTransformationTraceFromTraceMap(nameSpace, traceEObjectMap);
    }

    /**
     * Create {@link ResourceSet} which can handle pseudo trace models. It created and register pseudo namespace.
     * @param nameSpace pseudo namespace URI postfix
     * @return the {@link ResourceSet} which can handle pseudo trace model
     */
    public static ResourceSet createTraceResourceSet(String nameSpace) {
        return TransformationTraceLoader.createTraceResourceSet(nameSpace, null);
    }

    /**
     * Create {@link ResourceSet} which can handle pseudo trace models. It created and register pseudo namespace.
     * @param nameSpace pseudo namespace URI postfix
     * @param uriHandler {@link URIHandler} which helps resolve virtual {@link URI}
     * @return the {@link ResourceSet} which can handle pseudo trace model
     */
    @SuppressWarnings("WeakerAccess")
    public static ResourceSet createTraceResourceSet(String nameSpace, URIHandler uriHandler) {
        return TransformationTraceLoader.createTraceResourceSet(nameSpace, uriHandler);
    }

    /**
     * Save the trace object map. It convert it to pseudo trace model.
     *
     * @param traceEObjectMap the source -> target trace object map
     * @param nameSpace the name of trace. (usually source 2 target)
     * @param modelUri the model {@link URI} of the trace.
     * @param uriHandler optional {@link URIHandler} which helps resolve virtual {@link URI}
     * @return the {@link Resource} which contain the translated trace {@link EObject} map
     */
    public static Resource createTraceModelResourceFromEObjectMap(Map<EObject, List<EObject>> traceEObjectMap,
                                                                  String nameSpace,
                                                                  URI modelUri,
                                                                  URIHandler uriHandler) {
        return TransformationTraceLoader.createTraceModelResourceFromEObjectMap(traceEObjectMap, nameSpace, modelUri, uriHandler);
    }

    /**
     * Save trace list.
     *
     * @param trace list of trace:Trace entries
     * @param nameSpace the name of trace. (usually source 2 target)
     * @param modelUri the model {@link URI} of the trace.
     * @param uriHandler optional {@link URIHandler} which helps resolve virtual {@link URI}
     * @return the {@link Resource} which contain the trace entries
     */
    @SuppressWarnings("WeakerAccess")
    public static Resource createTraceModelResourceFromTraceList(List<EObject> trace,
                                                                 String nameSpace,
                                                                 URI modelUri,
                                                                 URIHandler uriHandler) {
        return TransformationTraceLoader.createTraceModelResourceFromTraceList(trace, nameSpace, modelUri, uriHandler);
    }

    /**
     * Create trace model {@link Resource}. It can contain pseudo trace model
     * @param nameSpace the name of trace. (usually source 2 target)
     * @param modelUri the model {@link URI} of the trace.
     * @param uriHandler optional {@link URIHandler} which helps resolve virtual {@link URI}
     * @return the empty {@link Resource} which used to add entries.
     */
    @SuppressWarnings("WeakerAccess")
    public static Resource createTraceModelResource(String nameSpace, URI modelUri,
                                                    URIHandler uriHandler) {
        return createTraceResourceSet(nameSpace, uriHandler).createResource(modelUri);
    }
}

/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * TUNED HYBRID VERSION - CHATGPT GO BASE + SELECTED CLAUDE OPTIMIZATIONS  									  *
 *****************************************************************************/
package org.adempiere.report.jasper;

import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.PropertyResourceBundle;
import java.util.logging.Level;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.JobName;

import org.adempiere.base.IServiceReferenceHolder;
import org.adempiere.base.Service;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.IProcessUI;
import org.compiere.model.MLanguage;
import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.model.MQuery;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.PrintInfo;
import org.compiere.model.SystemProperties;
import org.compiere.model.X_AD_PInstance_Para;
import org.compiere.print.MPrintFormat;
import org.compiere.print.PrintUtil;
import org.compiere.print.ServerReportCtl;
import org.compiere.process.ClientProcess;
import org.compiere.process.ProcessCall;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.tools.FileUtil;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Ini;
import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JRPropertiesUtil;
import net.sf.jasperreports.engine.JRQuery;
import net.sf.jasperreports.engine.JRVariable;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperReportsContext;
import net.sf.jasperreports.engine.SimpleJasperReportsContext;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.engine.export.JRTextExporter;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.engine.export.JRXmlExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.fill.JRBaseFiller;
import net.sf.jasperreports.engine.fill.JRFiller;
import net.sf.jasperreports.engine.fill.JRSwapFileVirtualizer;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.engine.util.JRSwapFile;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.engine.xml.JRXmlWriter;
import net.sf.jasperreports.export.Exporter;
import net.sf.jasperreports.export.ExporterInput;
import net.sf.jasperreports.export.ExporterOutput;
import net.sf.jasperreports.export.SimpleCsvExporterConfiguration;
import net.sf.jasperreports.export.SimpleExporterConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleHtmlReportConfiguration;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import net.sf.jasperreports.export.SimplePrintServiceExporterConfiguration;
import net.sf.jasperreports.export.SimpleTextExporterConfiguration;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.export.SimpleXlsReportConfiguration;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import net.sf.jasperreports.export.SimpleXmlExporterOutput;

/**
 * @author rlemeill
 * @author Ashley Ramdass
 * @author victor.perez@e-evolution.com
 * see FR 1906632 https://sourceforge.net/p/adempiere/feature-requests/382/
 * @author Teo Sarca, www.arhipac.ro
 * 			<li>FR [ 2581145 ] Jasper: Provide parameters info
 * @author Cristina Ghita, www.arhipac.ro
 * 			<li>BF [ 2778472 ] Subreport bug
 *
 * Tuned iDempiere 12 implementation. Keeps the core ResourceLoader, transaction,
 * JasperReports context, and export flow while adding a bounded in-memory report
 * cache, per-report compile serialization, reduced PInstance writes, and thresholded
 * performance logging.
 *
 * Optional SysConfig keys:
 * - JasperReport.DLDir: persistent report download/compile cache directory.
 * - JasperReport.DisableMemoryCache: Y disables the bounded in-memory JasperReport cache.
 * - JasperReport.DisableTimingLog: Y disables timing logs.
 * - JasperReport.TimingLogMinMs: minimum total duration to log (default 1000 ms; 0 logs all).
 * - JASPER_SWAP_MAX_PAGES: existing setting; <= 0 disables swap virtualizer.
 */
public class ReportStarter implements ProcessCall, ClientProcess
{
	public static final String IDEMPIERE_REPORT_TYPE = "IDEMPIERE_REPORT_TYPE";
	
	private static final String SUBREPORT_DIR = "SUBREPORT_DIR";	
	private static final String COLUMN_LOOKUP = "COLUMN_LOOKUP";
	private static final String CURRENT_LANG = "CURRENT_LANG";		
	private static final String RESOURCE_DIR = "RESOURCE_DIR";
	private static final int DEFAULT_SWAP_MAX_PAGES = 100;
	private static final int DEFAULT_IO_BUFFER_SIZE = 16 * 1024;
	private static final int DEFAULT_TIMING_LOG_MIN_MS = 1000;
	private static final int MAX_CACHED_REPORTS = 200;
	private static final int COMPILE_LOCK_STRIPES = 64;
	private static final String SYSCONFIG_DISABLE_TIMING_LOG = "JasperReport.DisableTimingLog";
	private static final String SYSCONFIG_TIMING_LOG_MIN_MS = "JasperReport.TimingLogMinMs";
	private static final String SYSCONFIG_DISABLE_MEMORY_CACHE = "JasperReport.DisableMemoryCache";
	private static final String SYSCONFIG_DOWNLOAD_DIR = "JasperReport.DLDir";
	/** Logger */
	private static final CLogger log = CLogger.getCLogger(ReportStarter.class);
	private static File REPORT_HOME = null;
    private static final JasperReportsContext jasperReportContext;

    /**
     * Bounded LRU cache of compiled JasperReport objects. JasperReport instances are
     * treated as read-only after compilation. File timestamp and length checks
     * invalidate entries when the source or compiled report changes.
     */
    private static final Map<String, CachedReport> REPORT_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, CachedReport>(64, 0.75f, true) {
                private static final long serialVersionUID = 1L;
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedReport> eldest) {
                    return size() > MAX_CACHED_REPORTS;
                }
            });

    /** Fixed lock stripes serialize compilation without retaining one lock per report forever. */
    private static final Object[] REPORT_COMPILE_LOCKS = createCompileLocks(COMPILE_LOCK_STRIPES);

    private static Object[] createCompileLocks(int count) {
        Object[] locks = new Object[count];
        for (int i = 0; i < count; i++)
            locks[i] = new Object();
        return locks;
    }

    private static Object getCompileLock(String key) {
        return REPORT_COMPILE_LOCKS[Math.floorMod(key.hashCode(), REPORT_COMPILE_LOCKS.length)];
    }
	
    static {
        String reportPath = SystemProperties.getReportPath();
        if (reportPath == null) {
        	REPORT_HOME = new File(Ini.getAdempiereHome() + File.separator + "reports");
        } else {
			REPORT_HOME = new File(reportPath);
        }
        
        // SimpleJasperReportsContext just same like DefaultJasperReportsContext, but DefaultJasperReportsContext is singleton, 
        // every thing setting for ReportStarter will effect to other "customize" jasper engine
        jasperReportContext = new SimpleJasperReportsContext();
         	
        // http://jasperreports.sourceforge.net/sample.reference/groovy/index.html#javaCompilers
        // http://jasperreports.sourceforge.net/api/net/sf/jasperreports/engine/JasperCompileManager.html
        // default is 1.8 but jasper will don't understand and break autobox feature
        // other value (org.eclipse.jdt.core.compiler.compliance, org.eclipse.jdt.core.compiler.codegen.targetPlatform) still keep 1.8
        jasperReportContext.setProperty("org.eclipse.jdt.core.compiler.source", "1.5");
        
        JRPropertiesUtil.getInstance(jasperReportContext).setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true");
    }

	private ProcessInfo processInfo;
	@SuppressWarnings("unused")
	private IProcessUI m_processUI;

	private WebResourceLoader webResourceLoader;
	private AttachmentResourceLoader attachmentResourceLoader;
	private ClassResourceLoader classResourceLoader;
	private FileResourceLoader fileResourceLoader;
	private BundleResourceLoader bundleResourceLoader;
	
	/**
     * Returns read only connection for reporting
     *
     * author Ashley Ramdass
     * @return Connection DB Connection
     */
    protected Connection getConnection()
    {
    	return DB.getReportingConnectionRO();
    }

    /**
	 *  Start the Jasper Report process.<br/>
	 *  Setup context class loader and do the actual work in {@link #startProcess0(Properties, ProcessInfo, Trx)}.
	 *  @param ctx context
	 *  @param pi standard process info
	 *  @param trx
	 *  @return true if success
	 */
    public boolean startProcess(Properties ctx, ProcessInfo pi, Trx trx)
    {
    	ClassLoader cl1 = Thread.currentThread().getContextClassLoader();
    	ClassLoader cl2 = JasperReport.class.getClassLoader();
    	try {
    		if (!cl1.equals(cl2)) {
    			Thread.currentThread().setContextClassLoader(cl2);
    		}
    		return startProcess0(ctx, pi, trx);
    	} finally {
    		if (!cl1.equals(Thread.currentThread().getContextClassLoader())) {
    			Thread.currentThread().setContextClassLoader(cl1);
    		}
    	}
    }
        
    /**
     * Start running of Jasper Report process
     * @param ctx
     * @param pi
     * @param trx
     * @return true if success
     */
    private boolean startProcess0(Properties ctx, ProcessInfo pi, Trx trx)
    {
        processInfo = pi;
        final boolean timingLogEnabled = !MSysConfig.getBooleanValue(SYSCONFIG_DISABLE_TIMING_LOG, false);
        final int timingLogMinMs = Math.max(0,
                MSysConfig.getIntValue(SYSCONFIG_TIMING_LOG_MIN_MS, DEFAULT_TIMING_LOG_MIN_MS));
        final long totalStartNanos = System.nanoTime();
        long resourceLoadNanos = 0L;
        long compileNanos = 0L;
        long connectionNanos = 0L;
        long fillNanos = 0L;
        long outputNanos = 0L;
        final List<JRSwapFileVirtualizer> virtualizers = new ArrayList<JRSwapFileVirtualizer>();
        // Preview viewers can still page report data in after openViewer returns.
        // Keep those virtualizers alive with the JasperPrint; clean all other modes.
        boolean keepVirtualizers = false;
        boolean retainVirtualizersForJasperPrintExport = false;

        try {
            Object recordCounts = null;
            int AD_PInstance_ID = pi.getAD_PInstance_ID();
            int Record_ID = pi.getRecord_ID();

            if (log.isLoggable(Level.INFO))
                log.info("Name=" + pi.getTitle() + " AD_PInstance_ID=" + AD_PInstance_ID + " Record_ID=" + Record_ID);

            String trxName = trx != null ? trx.getTrxName() : null;
            ReportInfo reportInfo = getReportInfo(pi, trxName);
            if (reportInfo == null || Util.isEmpty(reportInfo.getReportFilePath(), true))
                throw new AdempiereException("No Jasper report path configured for process " + pi.getAD_Process_ID());

            List<JasperPrint> jasperPrintList = new ArrayList<JasperPrint>();
            List<File> batchPDFExportList = new ArrayList<File>();
            List<File> exportFileList = new ArrayList<File>();
            PrintInfo printInfo = null;
            String reportFilePath = reportInfo.getReportFilePath();
            String[] reportPathList = reportFilePath.split(";");

            for (String configuredReportPath : reportPathList) {
                String reportPath = configuredReportPath != null ? configuredReportPath.trim() : null;
                if (Util.isEmpty(reportPath, true))
                    throw new AdempiereException("Invalid report file path: " + reportFilePath);

                if (reportPath.startsWith("@#LocalHttpAddr@")) {
                    String localaddr = Env.getContext(Env.getCtx(), Env.LOCAL_HTTP_ADDRESS);
                    if (!Util.isEmpty(localaddr))
                        reportPath = reportPath.replace("@#LocalHttpAddr@", localaddr);
                }

                HashMap<String, Object> params = new HashMap<String, Object>();
                if (AD_PInstance_ID > 0)
                    addProcessParameters(AD_PInstance_ID, params, trxName);
                addProcessInfoParameters(params, pi.getParameter());

                long resourceLoadStart = System.nanoTime();
                Object reportObject = getReport(reportPath, (String) params.get("ReportType"));
                if (reportObject == null || (reportObject instanceof File
                        && (!((File) reportObject).isFile() || !((File) reportObject).canRead()))) {
                    log.warning("No report file found for given type, falling back to " + reportPath);
                    reportObject = getReport(reportPath);
                }
                resourceLoadNanos += System.nanoTime() - resourceLoadStart;

                File reportFile = null;
                URL reportURL = null;
                if (reportObject instanceof File) {
                    reportFile = (File) reportObject;
                    if (!reportFile.isFile() || !reportFile.canRead())
                        reportFile = null;
                } else if (reportObject instanceof URL) {
                    reportURL = (URL) reportObject;
                }

                if (reportFile == null && reportURL == null)
                    throw new AdempiereException("Cannot load report from path: " + reportPath);

                long compileStart = System.nanoTime();
                JasperInfo jasperInfo = reportFile != null ? getJasperInfo(reportFile) : getJasperInfo(reportURL);
                compileNanos += System.nanoTime() - compileStart;
                if (jasperInfo == null || jasperInfo.getJasperReport() == null)
                    throw new AdempiereException("Cannot compile or load Jasper report: " + reportPath);

                JasperReport jasperReport = jasperInfo.getJasperReport();
                String jasperName = jasperInfo.getJasperName();
                File reportDir = jasperInfo.getReportDir();

                String fileResourcePath = null;
                if (reportDir != null) {
                    fileResourcePath = reportDir.getAbsolutePath();
                    if (!fileResourcePath.endsWith("/") && !fileResourcePath.endsWith("\\"))
                        fileResourcePath += File.separator;
                }

                if (WebResourceLoader.isWebResourcePath(reportPath)) {
                    String webPath = reportPath.substring(0, reportPath.lastIndexOf("/") + 1);
                    params.put(SUBREPORT_DIR, webPath);
                    params.put(RESOURCE_DIR, webPath);
                } else if (ClassResourceLoader.isClassResourcePath(reportPath)) {
                    params.put(SUBREPORT_DIR, getClassResourceLoader().getRelatedResourcesPath());
                    params.put(RESOURCE_DIR, getClassResourceLoader().getRelatedResourcesPath());
                } else if (BundleResourceLoader.isBundleResourcePath(reportPath)) {
                    params.put(SUBREPORT_DIR, getBundleResourceLoader().getRelatedResourcesPath());
                    params.put(RESOURCE_DIR, getBundleResourceLoader().getRelatedResourcesPath());
                } else {
                    params.put(SUBREPORT_DIR, fileResourcePath);
                    params.put(RESOURCE_DIR, fileResourcePath);
                }

                if (pi.getTable_ID() > 0 && Record_ID <= 0 && pi.getRecord_IDs() != null && !pi.getRecord_IDs().isEmpty())
                    jasperReport = processRecordIds(ctx, pi, trxName, jasperInfo, jasperReport);

                long subreportCompileStart = System.nanoTime();
                File[] subreports;
                if (WebResourceLoader.isWebResourcePath(reportPath)) {
                    subreports = new File[0];
                } else if (ClassResourceLoader.isClassResourcePath(reportPath)) {
                    subreports = getClassResourceLoader().getSubreports(reportPath);
                } else if (BundleResourceLoader.isBundleResourcePath(reportPath)) {
                    subreports = getBundleResourceLoader().getSubreports(reportPath);
                } else if (AttachmentResourceLoader.isAttachmentResourcePath(reportPath)) {
                    subreports = getAttachmentResourceLoader().getSubreports(reportPath);
                } else {
                    subreports = getFileResourceLoader().getSubreports(reportFile, reportDir);
                }

                if (subreports != null) {
                    for (File subreport : subreports) {
                        if (subreport == null || !subreport.isFile())
                            continue;
                        String lowerName = subreport.getName().toLowerCase(Locale.ROOT);
                        if (lowerName.endsWith(".jasper") || lowerName.endsWith(".jrxml")) {
                            JasperInfo subInfo = getJasperInfo(subreport);
                            if (subInfo != null && subInfo.getJasperReport() != null && subInfo.getJasperFile() != null)
                                params.put(subInfo.getJasperName(), subInfo.getJasperFile().getAbsolutePath());
                        }
                    }
                }
                compileNanos += System.nanoTime() - subreportCompileStart;

                if (Record_ID > 0)
                    params.put("RECORD_ID", Integer.valueOf(Record_ID));

                params.put("AD_PINSTANCE_ID", Integer.valueOf(AD_PInstance_ID));
                params.put("AD_CLIENT_ID", Integer.valueOf(Env.getAD_Client_ID(Env.getCtx())));
                params.put("AD_ROLE_ID", Integer.valueOf(Env.getAD_Role_ID(Env.getCtx())));
                params.put("AD_USER_ID", Integer.valueOf(Env.getAD_User_ID(Env.getCtx())));
                params.put("AD_CLIENT_NAME", Env.getContext(Env.getCtx(), Env.AD_CLIENT_NAME));
                params.put("AD_ROLE_NAME", Env.getContext(Env.getCtx(), Env.AD_ROLE_NAME));
                params.put("AD_USER_NAME", Env.getContext(Env.getCtx(), Env.AD_USER_NAME));
                params.put("AD_ORG_NAME", Env.getContext(Env.getCtx(), Env.AD_ORG_NAME));
                params.put("BASE_DIR", REPORT_HOME.getAbsolutePath());

                Language currLang = Env.getLanguage(Env.getCtx());
                if (params.get("AD_Language") != null || params.get(CURRENT_LANG) != null) {
                    String langInfo = params.get("AD_Language") != null
                            ? params.get("AD_Language").toString()
                            : params.get(CURRENT_LANG).toString();
                    currLang = Language.getLanguage(langInfo);
                }

                String printerName = null;
                MPrintFormat printFormat = null;
                ProcessInfoParameter[] pip = pi.getParameter();
                if (pip != null) {
                    for (ProcessInfoParameter parameter : pip) {
                        if (ServerReportCtl.PARAM_PRINT_FORMAT.equalsIgnoreCase(parameter.getParameterName()))
                            printFormat = (MPrintFormat) parameter.getParameter();
                        if (ServerReportCtl.PARAM_PRINT_INFO.equalsIgnoreCase(parameter.getParameterName()))
                            printInfo = (PrintInfo) parameter.getParameter();
                        if (ServerReportCtl.PARAM_PRINTER_NAME.equalsIgnoreCase(parameter.getParameterName()))
                            printerName = (String) parameter.getParameter();
                    }
                }

                if (printFormat != null) {
                    if (printInfo != null && printInfo.isDocument())
                        currLang = printFormat.getLanguage();
                    if (printerName == null)
                        printerName = printFormat.getPrinterName();
                }

                if (pi.getAD_Process_ID() > 0) {
                    // MProcess.get() uses the model cache and avoids an unnecessary DB read.
                    MProcess process = MProcess.get(pi.getAD_Process_ID());
                    String processFileNamePattern = null;
                    if (printFormat != null) {
                        Language language = printFormat.getLanguage();
                        processFileNamePattern = printFormat.get_Translation("FileNamePattern", language.getAD_Language());
                    }
                    if (processFileNamePattern == null && process != null && process.getFileNamePattern() != null)
                        processFileNamePattern = process.getFileNamePattern();
                    if (!Util.isEmpty(processFileNamePattern, true)) {
                        String filename = FileUtil.parseTitle(Env.getCtx(), processFileNamePattern,
                                pi.getTable_ID(), Record_ID, 0, trxName);
                        pi.setTitle(filename);
                    }
                }

                params.put(CURRENT_LANG, currLang.getAD_Language());
                params.put(JRParameter.REPORT_LOCALE, currLang.getLocale());
                params.put(COLUMN_LOOKUP, new ColumnLookup(currLang));

                // Update PInstance language only when it actually changes.
                // Preserve core failure semantics: if the required language update fails,
                // do not continue with a potentially inconsistent process instance.
                if (AD_PInstance_ID > 0 && currLang != null) {
                    MLanguage mLanguage = MLanguage.get(ctx, currLang.getAD_Language());
                    if (mLanguage == null)
                        throw new AdempiereException("Language not found: " + currLang.getAD_Language());
                    MPInstance pInstance = new MPInstance(ctx, AD_PInstance_ID, null);
                    if (pInstance.getAD_Language_ID() != mLanguage.getAD_Language_ID()) {
                        pInstance.setAD_Language_ID(mLanguage.getAD_Language_ID());
                        pInstance.saveEx();
                    }
                }

                Object resourceBundleObject = null;
                String bundleName = jasperReport.getResourceBundle();
                if (bundleName == null)
                    bundleName = jasperName;

                if (AttachmentResourceLoader.isAttachmentResourcePath(reportPath)) {
                    resourceBundleObject = getAttachmentResourceLoader().getResourceBundle(bundleName, currLang);
                } else if (ClassResourceLoader.isClassResourcePath(reportPath)) {
                    resourceBundleObject = getClassResourceLoader().getResourceBundle(bundleName, currLang);
                } else if (BundleResourceLoader.isBundleResourcePath(reportPath)) {
                    resourceBundleObject = getBundleResourceLoader().getResourceBundle(bundleName, currLang);
                } else if (WebResourceLoader.isWebResourcePath(reportPath)) {
                    resourceBundleObject = getWebResourceLoader().getResourceBundle(reportPath, bundleName, currLang);
                } else {
                    resourceBundleObject = getFileResourceLoader().getResourceBundle(fileResourcePath, bundleName, currLang);
                }

                PropertyResourceBundle propertyResourceBundle = null;
                if (resourceBundleObject != null) {
                    try (InputStream resourceInput = resourceBundleObject instanceof File
                            ? new FileInputStream((File) resourceBundleObject)
                            : ((URL) resourceBundleObject).openStream()) {
                        propertyResourceBundle = new PropertyResourceBundle(resourceInput);
                        params.put("RESOURCE", propertyResourceBundle);
                    } catch (IOException e) {
                        log.log(Level.WARNING, "Unable to load Jasper resource bundle '" + bundleName + "' for " + reportPath, e);
                    }
                }
                params.put(JRParameter.REPORT_RESOURCE_BUNDLE,
                        new MsgResourceBundle(propertyResourceBundle, currLang.getLocale(),
                                currLang.getAD_Language(), Env.isSOTrx(Env.getCtx())));

                Connection conn = null;
                JRSwapFileVirtualizer virtualizer = null;
                int maxPages = MSysConfig.getIntValue(MSysConfig.JASPER_SWAP_MAX_PAGES, DEFAULT_SWAP_MAX_PAGES);

                try {
                    long connectionStart = System.nanoTime();
                    if (trx != null)
                        conn = trx.getConnection();
                    else
                        conn = getConnection();
                    connectionNanos += System.nanoTime() - connectionStart;

                    // A non-positive configured page count disables disk virtualizing.
                    // This can reduce disk I/O for small reports, at the cost of heap usage.
                    if (maxPages > 0) {
                        String swapPath = System.getProperty("java.io.tmpdir");
                        JRSwapFile swapFile = new JRSwapFile(swapPath, 1024, 1024);
                        virtualizer = new JRSwapFileVirtualizer(maxPages, swapFile, true);
                        virtualizers.add(virtualizer);
                        params.put(JRParameter.REPORT_VIRTUALIZER, virtualizer);
                    }

                    long fillStart = System.nanoTime();
                    JRBaseFiller filler = JRFiller.createFiller(jasperReportContext, jasperReport);
                    JasperPrint jasperPrint = filler.fill(params, conn);
                    jasperPrint.setName(pi.getTitle());
                    recordCounts = filler.getVariableValue(JRVariable.REPORT_COUNT);
                    fillNanos += System.nanoTime() - fillStart;

                    long outputStart = System.nanoTime();
                    if (!processInfo.isExport()) {
                        if (reportInfo.isDirectPrint() || processInfo.isBatch()) {
                            if (!processInfo.isBatch())
                                doDirectPrint(pi, printerName, printFormat, printInfo, jasperPrint);
                            else
                                doBatchExport(jasperPrint, batchPDFExportList);
                        } else {
                            if (printInfo == null)
                                printInfo = new PrintInfo(pi);
                            jasperPrintList.add(jasperPrint);
                            // The viewer may read pages after openViewer() returns.
                            if (virtualizer != null)
                                virtualizer.setReadOnly(true);
                        }
                    } else {
                        doExport(pi, jasperPrint, exportFileList);
                        if ("JasperPrint".equalsIgnoreCase(pi.getExportFileExtension())) {
                            // The returned JasperPrint may still read pages from the virtualizer.
                            retainVirtualizersForJasperPrintExport = true;
                            if (virtualizer != null)
                                virtualizer.setReadOnly(true);
                        }
                    }
                    outputNanos += System.nanoTime() - outputStart;
                } catch (JRException e) {
                    throw new AdempiereException(e.getLocalizedMessage()
                            + (e.getCause() != null ? " -> " + e.getCause().getLocalizedMessage() : ""), e);
                } finally {
                    // The transaction owns trx.getConnection(); never close it here.
                    if (trx == null && conn != null) {
                        try {
                            conn.close();
                        } catch (SQLException e) {
                            log.log(Level.WARNING, "Unable to close Jasper reporting connection", e);
                        }
                    }
                }
            }

            if (batchPDFExportList.size() > 0) {
                if (batchPDFExportList.size() == 1) {
                    processInfo.setPDFReport(batchPDFExportList.get(0));
                } else {
                    try {
                        File pdfFile = File.createTempFile(FileUtil.makePrefix(processInfo.getTitle()), ".pdf");
                        Util.mergePdf(batchPDFExportList, pdfFile);
                        processInfo.setPDFReport(pdfFile);
                    } catch (Exception e) {
                        throw new AdempiereException("Unable to merge batch Jasper PDFs", e);
                    }
                }
            } else if (exportFileList.size() > 0) {
                if (exportFileList.size() == 1) {
                    processInfo.setExportFile(exportFileList.get(0));
                } else {
                    try {
                        processInfo.setExportFile(createMultiFileArchive(exportFileList));
                    } catch (Exception e) {
                        throw new AdempiereException("Unable to create Jasper export archive", e);
                    }
                }
            } else if (!processInfo.isExport()) {
                if (jasperPrintList.size() == 1) {
                    JRViewerProvider viewerLauncher = getViewerProvider();
                    if (viewerLauncher == null)
                        throw new AdempiereException("Cannot find a Jasper viewer provider");
                    JasperPrint jasperPrint = jasperPrintList.get(0);
                    if (!Util.isEmpty(processInfo.getReportType()))
                        jasperPrint.setProperty(IDEMPIERE_REPORT_TYPE, processInfo.getReportType());
                    try {
                        viewerLauncher.openViewer(jasperPrint, pi.getTitle(), printInfo);
                        keepVirtualizers = true;
                    } catch (JRException e) {
                        throw new AdempiereException(e.getLocalizedMessage()
                                + (e.getCause() != null ? " -> " + e.getCause().getLocalizedMessage() : ""), e);
                    }
                } else if (jasperPrintList.size() > 1) {
                    JRViewerProviderList viewerLauncher = getViewerProviderList();
                    if (viewerLauncher == null)
                        throw new AdempiereException("Cannot find a viewer provider for multiple Jasper reports");
                    try {
                        viewerLauncher.openViewer(jasperPrintList, pi.getTitle(), printInfo);
                        keepVirtualizers = true;
                    } catch (JRException e) {
                        throw new AdempiereException(e.getLocalizedMessage()
                                + (e.getCause() != null ? " -> " + e.getCause().getLocalizedMessage() : ""), e);
                    }
                }
            }

            if (recordCounts instanceof Integer)
                processInfo.setRowCount((Integer) recordCounts);
            pi.setSummary(Msg.getMsg(Env.getCtx(), "Success"), false);
            // Retain JasperPrint virtualizers only after the entire process completed successfully.
            if (retainVirtualizersForJasperPrintExport)
                keepVirtualizers = true;
            return true;
        } finally {
            if (!keepVirtualizers) {
                for (JRSwapFileVirtualizer virtualizer : virtualizers) {
                    try {
                        virtualizer.cleanup();
                    } catch (Exception e) {
                        log.log(Level.WARNING, "Unable to clean Jasper virtualizer resources", e);
                    }
                }
            }
            if (timingLogEnabled) {
                long totalMs = (System.nanoTime() - totalStartNanos) / 1_000_000L;
                if (totalMs >= timingLogMinMs) {
                    log.info("JasperReport timing AD_Process_ID=" + pi.getAD_Process_ID()
                            + " AD_PInstance_ID=" + pi.getAD_PInstance_ID()
                            + " total=" + totalMs + "ms"
                            + " [resource=" + (resourceLoadNanos / 1_000_000L) + "ms"
                            + ", compile=" + (compileNanos / 1_000_000L) + "ms"
                            + ", connection=" + (connectionNanos / 1_000_000L) + "ms"
                            + ", fill=" + (fillNanos / 1_000_000L) + "ms"
                            + ", output=" + (outputNanos / 1_000_000L) + "ms"
                            + ", virtualizers=" + virtualizers.size()
                            + ", retained=" + keepVirtualizers + "]");
                }
            }
        }
    }

	private File createMultiFileArchive(List<File> exportFileList) throws Exception {
		File archiveFile = File.createTempFile(FileUtil.makePrefix(processInfo.getTitle()), ".zip");
		boolean completed = false;
		try {
			try (FileOutputStream out = new FileOutputStream(archiveFile);
					ZipOutputStream zip = new ZipOutputStream(out)) {
				zip.setMethod(ZipOutputStream.DEFLATED);
				// DEFAULT_COMPRESSION is a better CPU/size trade-off than BEST_COMPRESSION for report exports.
				zip.setLevel(Deflater.DEFAULT_COMPRESSION);
				Set<String> entryNames = new HashSet<String>();
				byte[] buffer = new byte[DEFAULT_IO_BUFFER_SIZE];
				int index = 0;
				for (File file : exportFileList) {
					index++;
					if (file == null || !file.isFile() || !file.canRead())
						throw new IOException("Export file is missing or unreadable: " + file);
					String entryName = file.getName();
					if (!entryNames.add(entryName)) {
						String prefix = String.format(Locale.ROOT, "%03d_", index);
						entryName = prefix + entryName;
						while (!entryNames.add(entryName))
							entryName = prefix + index + "_" + entryName;
					}
					zip.putNextEntry(new ZipEntry(entryName));
					try (InputStream in = new FileInputStream(file)) {
						int read;
						while ((read = in.read(buffer)) != -1)
							zip.write(buffer, 0, read);
					}
					zip.closeEntry();
				}
			}
			completed = true;
			return archiveFile;
		} finally {
			if (!completed && archiveFile.exists() && !archiveFile.delete())
				log.warning("Unable to delete incomplete Jasper export archive: " + archiveFile);
		}
	}

	/**
	 * Do batch export of JasperPrint
	 * @param jasperPrint
	 * @param batchExportList
	 * @throws JRException
	 */
	private void doBatchExport(JasperPrint jasperPrint, List<File> batchExportList) throws JRException {
		File destinationFile = null;
		File outputFile = null;
		final boolean useTemporaryDestination = processInfo.getPDFFileName() == null;
		boolean completed = false;
		try {
			if (useTemporaryDestination) {
				outputFile = File.createTempFile(FileUtil.makePrefix(jasperPrint.getName()), ".pdf");
			} else {
				destinationFile = FileUtil.createFile(processInfo.getPDFFileName());
				Path destinationPath = destinationFile.toPath().toAbsolutePath().normalize();
				Path parent = destinationPath.getParent();
				if (parent == null)
					throw new IOException("Batch PDF destination has no parent directory: " + destinationPath);
				Files.createDirectories(parent);
				outputFile = Files.createTempFile(parent,
						FileUtil.makePrefix(destinationFile.getName()) + "-", ".tmp").toFile();
			}

			JRPdfExporter exporter = new JRPdfExporter(jasperReportContext);
			exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
			try (FileOutputStream output = new FileOutputStream(outputFile)) {
				exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
				exporter.exportReport();
			}

			if (!useTemporaryDestination) {
				Path sourcePath = outputFile.toPath();
				Path targetPath = destinationFile.toPath().toAbsolutePath().normalize();
				try {
					Files.move(sourcePath, targetPath,
							StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException e) {
					Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
				}
				outputFile = null; // moved to the configured destination
				batchExportList.add(destinationFile);
			} else {
				batchExportList.add(outputFile);
			}
			completed = true;
		} catch (IOException e) {
			throw new AdempiereException("Cannot create batch Jasper PDF", e);
		} finally {
			if (!completed && outputFile != null && outputFile.exists() && !outputFile.delete())
				log.warning("Unable to delete incomplete batch PDF: " + outputFile);
		}
	}

    /**
     * Add process info record ids to report query (multiple or)
     * @param ctx
     * @param pi
     * @param trxName
     * @param jasperData
     * @param jasperReport
     * @return JasReport
     */
	private JasperReport processRecordIds(Properties ctx, ProcessInfo pi, String trxName, JasperInfo jasperData,
			JasperReport jasperReport) {
		File jrxmlFile = null;
		try {
			if (jasperReport == null)
				throw new AdempiereException("Jasper report is null; cannot apply selected Record IDs");

			JRQuery originalQuery = jasperReport.getQuery();
			if (originalQuery == null || Util.isEmpty(originalQuery.getText(), true))
				throw new AdempiereException("Report query is empty; cannot apply selected Record IDs");

			String originalQueryText = originalQuery.getText();
			MTable table = new MTable(ctx, pi.getTable_ID(), trxName);
			String tableName = table.getTableName();
			String originalQueryUpper = originalQueryText.toUpperCase(Locale.ROOT);
			int tableIndex = originalQueryUpper.indexOf(" " + tableName.toUpperCase(Locale.ROOT));
			if (tableIndex < 0)
				throw new AdempiereException("Cannot identify table " + tableName + " in the Jasper query");

			int afterTableIndex = tableIndex + tableName.length() + 1;
			String tableRemainder = originalQueryText.substring(afterTableIndex).trim();
			String tableAlias = tableName;
			if (!tableRemainder.isEmpty() && !tableRemainder.startsWith(",")) {
				String[] aliasTokens = tableRemainder.split("[\\s,]+", 3);
				int aliasTokenIndex = "AS".equalsIgnoreCase(aliasTokens[0]) ? 1 : 0;
				if (aliasTokenIndex < aliasTokens.length) {
					String candidate = aliasTokens[aliasTokenIndex].replace("\"", "");
					if (!isSqlClauseKeyword(candidate))
						tableAlias = candidate;
				}
			}

			MQuery query = new MQuery(tableName);
			for (int recordId : pi.getRecord_IDs()) {
				if (recordId <= 0)
					throw new AdempiereException("Invalid Record ID: " + recordId);
				// Record IDs are validated positive integers; preserve the core MQuery restriction format.
				query.addRestriction(tableAlias + "." + tableName + "_ID" + MQuery.EQUAL + recordId, false, 0);
			}

			String filter = query.toString();
			String newQueryText = appendRecordIdFilter(originalQueryText, filter);

			jrxmlFile = File.createTempFile(FileUtil.makePrefix(jasperReport.getName()), ".jrxml");
			try (FileOutputStream output = new FileOutputStream(jrxmlFile)) {
				JRXmlWriter.writeReport(jasperReport, output, "UTF-8");
			}

			JasperDesign jasperDesign = JRXmlLoader.load(jrxmlFile);
			JRDesignQuery newQuery = new JRDesignQuery();
			newQuery.setText(newQueryText);
			jasperDesign.setQuery(newQuery);

			JasperCompileManager manager = JasperCompileManager.getInstance(jasperReportContext);
			JasperReport filteredReport = manager.compile(jasperDesign);
			if (filteredReport == null)
				throw new AdempiereException("Jasper compiler returned an empty report after applying Record IDs");

			jasperData.jasperReport = filteredReport;
			return filteredReport;
		} catch (Exception e) {
			log.log(Level.SEVERE, "Failed to apply selected Record IDs to Jasper query; report execution aborted", e);
			throw e instanceof AdempiereException
					? (AdempiereException) e
					: new AdempiereException("Unable to apply selected Record IDs; refusing to run an unfiltered report", e);
		} finally {
			if (jrxmlFile != null && jrxmlFile.exists() && !jrxmlFile.delete())
				log.warning("Unable to delete temporary Jasper JRXML file: " + jrxmlFile);
		}
	}

	private static boolean isSqlClauseKeyword(String value) {
		return "WHERE".equalsIgnoreCase(value) || "JOIN".equalsIgnoreCase(value)
				|| "INNER".equalsIgnoreCase(value) || "LEFT".equalsIgnoreCase(value)
				|| "RIGHT".equalsIgnoreCase(value) || "FULL".equalsIgnoreCase(value)
				|| "CROSS".equalsIgnoreCase(value) || "ON".equalsIgnoreCase(value)
				|| "GROUP".equalsIgnoreCase(value) || "ORDER".equalsIgnoreCase(value)
				|| "HAVING".equalsIgnoreCase(value) || "LIMIT".equalsIgnoreCase(value)
				|| "OFFSET".equalsIgnoreCase(value) || "FETCH".equalsIgnoreCase(value)
				|| "UNION".equalsIgnoreCase(value) || "FOR".equalsIgnoreCase(value);
	}

	/**
	 * Adds the selected-record filter before top-level grouping/ordering/pagination clauses.
	 * This avoids producing invalid SQL such as "ORDER BY ... AND ..." and ignores nested
	 * subqueries, quoted strings, and SQL comments while locating clauses.
	 */
	private static String appendRecordIdFilter(String sql, String filter) {
		String workingSql = sql != null ? sql.trim() : "";
		boolean hasSemicolon = workingSql.endsWith(";");
		if (hasSemicolon)
			workingSql = workingSql.substring(0, workingSql.length() - 1).trim();

		int unionIndex = findTopLevelSqlKeyword(workingSql, "UNION", null);
		if (unionIndex >= 0)
			throw new AdempiereException("Record ID filtering for UNION report queries is not supported safely");

		int suffixIndex = -1;
		String[][] suffixKeywords = {
				{"GROUP", "BY"}, {"HAVING", null}, {"WINDOW", null}, {"ORDER", "BY"},
				{"LIMIT", null}, {"OFFSET", null}, {"FETCH", null},
				{"FOR", "UPDATE"}, {"FOR", "SHARE"}, {"FOR", "NO"}, {"FOR", "KEY"}
		};
		for (String[] keyword : suffixKeywords) {
			int candidate = findTopLevelSqlKeyword(workingSql, keyword[0], keyword[1]);
			if (candidate >= 0 && (suffixIndex < 0 || candidate < suffixIndex))
				suffixIndex = candidate;
		}

		String prefix = suffixIndex >= 0 ? workingSql.substring(0, suffixIndex).trim() : workingSql;
		String suffix = suffixIndex >= 0 ? workingSql.substring(suffixIndex).trim() : "";
		boolean hasWhere = findTopLevelSqlKeyword(prefix, "WHERE", null) >= 0;
		String filtered = prefix + (hasWhere ? " AND " : " WHERE ") + filter;
		if (!suffix.isEmpty())
			filtered += " " + suffix;
		if (hasSemicolon)
			filtered += ";";
		return filtered;
	}

	/** Returns the index of a top-level SQL keyword, optionally followed by another keyword. */
	private static int findTopLevelSqlKeyword(String sql, String keyword, String nextKeyword) {
		String upper = sql.toUpperCase(Locale.ROOT);
		int depth = 0;
		boolean singleQuoted = false;
		boolean doubleQuoted = false;
		boolean lineComment = false;
		boolean blockComment = false;
		int length = upper.length();
		for (int i = 0; i < length; i++) {
			char c = upper.charAt(i);
			char next = i + 1 < length ? upper.charAt(i + 1) : '\0';
			if (lineComment) {
				if (c == '\n' || c == '\r') lineComment = false;
				continue;
			}
			if (blockComment) {
				if (c == '*' && next == '/') { blockComment = false; i++; }
				continue;
			}
			if (singleQuoted) {
				if (c == '\'' && next == '\'') i++;
				else if (c == '\'') singleQuoted = false;
				continue;
			}
			if (doubleQuoted) {
				if (c == '"' && next == '"') i++;
				else if (c == '"') doubleQuoted = false;
				continue;
			}
			if (c == '-' && next == '-') { lineComment = true; i++; continue; }
			if (c == '/' && next == '*') { blockComment = true; i++; continue; }
			if (c == '\'') { singleQuoted = true; continue; }
			if (c == '"') { doubleQuoted = true; continue; }
			if (c == '(') { depth++; continue; }
			if (c == ')') { if (depth > 0) depth--; continue; }
			if (depth != 0 || !Character.isLetter(c)) continue;
			if (i > 0 && (Character.isLetterOrDigit(upper.charAt(i - 1)) || upper.charAt(i - 1) == '_')) continue;
			int wordEnd = i + 1;
			while (wordEnd < length && (Character.isLetterOrDigit(upper.charAt(wordEnd)) || upper.charAt(wordEnd) == '_'))
				wordEnd++;
			if (!upper.substring(i, wordEnd).equals(keyword)) { i = wordEnd - 1; continue; }
			if (nextKeyword == null) return i;
			int nextStart = wordEnd;
			while (nextStart < length && Character.isWhitespace(upper.charAt(nextStart))) nextStart++;
			int nextEnd = nextStart;
			while (nextEnd < length && (Character.isLetterOrDigit(upper.charAt(nextEnd)) || upper.charAt(nextEnd) == '_'))
				nextEnd++;
			if (nextEnd > nextStart && upper.substring(nextStart, nextEnd).equals(nextKeyword)) return i;
			i = wordEnd - 1;
		}
		return -1;
	}

	/**
	 * Direct print
	 * @param pi
	 * @param printerName
	 * @param printFormat
	 * @param printInfo
	 * @param jasperPrint
	 * @throws JRException
	 */
	private void doDirectPrint(ProcessInfo pi, String printerName, MPrintFormat printFormat, PrintInfo printInfo,
			JasperPrint jasperPrint) throws JRException {
		// Get printer job
		PrinterJob printerJob = PrintUtil.getPrinterJob(printerName);
		// Set print request attributes

		//	Paper Attributes:
		PrintRequestAttributeSet prats = new HashPrintRequestAttributeSet();

		//	add:				copies, job-name, priority
		if (printInfo == null || printInfo.isDocumentCopy() || printInfo.getCopies() < 1) // @Trifon
			prats.add (new Copies(1));
		else
			prats.add (new Copies(printInfo.getCopies()));
		Locale locale = Language.getLoginLanguage().getLocale();
		// @Trifon
		String printFormat_name = printFormat == null ? "" : printFormat.getName();
		int numCopies = printInfo == null ? 0 : printInfo.getCopies();
		prats.add(new JobName(printFormat_name + "_" + pi.getRecord_ID(), locale));
		prats.add(PrintUtil.getJobPriority(jasperPrint.getPages().size(), numCopies, true));

		// Create print service exporter
		JRPrintServiceExporter exporter = new JRPrintServiceExporter();
		// Set parameters
		exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
		SimplePrintServiceExporterConfiguration configuration = new SimplePrintServiceExporterConfiguration();
		configuration.setPrintService(printerJob.getPrintService());
		configuration.setPrintServiceAttributeSet(printerJob.getPrintService().getAttributes());
		configuration.setPrintRequestAttributeSet(prats);
		configuration.setDisplayPageDialog(false);
		configuration.setDisplayPrintDialog(false);
		exporter.setConfiguration(configuration);
		// Print report / document
		exporter.exportReport();
	}

	/**
	 * Perform export of JasperPrint
	 * @param pi
	 * @param jasperPrint
	 * @param exportFileList
	 * @throws JRException
	 */
	private void doExport(ProcessInfo pi, JasperPrint jasperPrint, List<File> exportFileList) throws JRException {
		String ext = pi.getExportFileExtension();
		if ("JasperPrint".equalsIgnoreCase(ext)) {
			pi.setInternalReportObject(jasperPrint);
			return;
		}
		if (Util.isEmpty(ext, true))
			ext = "pdf";
		else
			ext = ext.trim().toLowerCase(Locale.ROOT);

		// Keep the output extension consistent with the exporter selected below.
		if (!("pdf".equals(ext) || "ps".equals(ext) || "xml".equals(ext)
				|| "csv".equals(ext) || "ssv".equals(ext) || "txt".equals(ext)
				|| "html".equals(ext) || "htm".equals(ext) || "xls".equals(ext) || "xlsx".equals(ext))) {
			log.warning("Unsupported Jasper export extension '" + ext + "'; using PDF");
			ext = "pdf";
		}

		File exportFile = null;
		boolean completed = false;
		try {
			exportFile = File.createTempFile(FileUtil.makePrefix(jasperPrint.getName()), "." + ext);
			try (FileOutputStream outputStream = new FileOutputStream(exportFile)) {
				Exporter<ExporterInput, ?, ?, ? extends ExporterOutput> exporter;
				if ("pdf".equals(ext)) {
					JRPdfExporter export = new JRPdfExporter(jasperReportContext);
					SimplePdfExporterConfiguration config = new SimplePdfExporterConfiguration();
					export.setConfiguration(config);
					export.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
					exporter = export;
					JREventManage.sentPdfExporterConfigurationEvent(export, config, pi);
				} else if ("ps".equals(ext)) {
					JRPrintServiceExporter export = new JRPrintServiceExporter(jasperReportContext);
					SimplePrintServiceExporterConfiguration config = new SimplePrintServiceExporterConfiguration();
					export.setConfiguration(config);
					export.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
					exporter = export;
				} else if ("xml".equals(ext)) {
					JRXmlExporter export = new JRXmlExporter(jasperReportContext);
					SimpleExporterConfiguration config = new SimpleExporterConfiguration();
					export.setConfiguration(config);
					export.setExporterOutput(new SimpleXmlExporterOutput(outputStream));
					exporter = export;
				} else if ("csv".equals(ext) || "ssv".equals(ext)) {
					JRCsvExporter export = new JRCsvExporter(jasperReportContext);
					SimpleCsvExporterConfiguration config = new SimpleCsvExporterConfiguration();
					if ("ssv".equals(ext))
						config.setFieldDelimiter(";");
					export.setConfiguration(config);
					export.setExporterOutput(new SimpleWriterExporterOutput(outputStream));
					exporter = export;
				} else if ("txt".equals(ext)) {
					JRTextExporter export = new JRTextExporter(jasperReportContext);
					SimpleTextExporterConfiguration config = new SimpleTextExporterConfiguration();
					export.setConfiguration(config);
					export.setExporterOutput(new SimpleWriterExporterOutput(outputStream));
					exporter = export;
				} else if ("html".equals(ext) || "htm".equals(ext)) {
					HtmlExporter export = new HtmlExporter();
					SimpleHtmlReportConfiguration config = new SimpleHtmlReportConfiguration();
					config.setEmbedImage(true);
					config.setAccessibleHtml(true);
					export.setExporterOutput(new SimpleHtmlExporterOutput(outputStream));
					export.setConfiguration(config);
					exporter = export;
				} else if ("xls".equals(ext)) {
					JRXlsExporter export = new JRXlsExporter(jasperReportContext);
					SimpleXlsReportConfiguration config = new SimpleXlsReportConfiguration();
					config.setOnePagePerSheet(false);
					export.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
					export.setConfiguration(config);
					exporter = export;
				} else {
					JRXlsxExporter export = new JRXlsxExporter(jasperReportContext);
					SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
					config.setOnePagePerSheet(false);
					export.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
					export.setConfiguration(config);
					exporter = export;
				}

			exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
			exporter.exportReport();
		}
			exportFileList.add(exportFile);
			completed = true;
		} catch (IOException e) {
			throw new AdempiereException("Cannot export Jasper report as " + ext, e);
		} finally {
			if (!completed && exportFile != null && exportFile.exists() && !exportFile.delete())
				log.warning("Unable to delete incomplete Jasper export file: " + exportFile);
		}
	}

    private static IServiceReferenceHolder<JRViewerProviderList> s_viewerProviderListReference = null;
    
    /**
     * 
     * @return {@link JRViewerProviderList}
     */
	public static synchronized JRViewerProviderList getViewerProviderList() {
		JRViewerProviderList viewerLauncher = null;
		if (s_viewerProviderListReference != null) {
			viewerLauncher = s_viewerProviderListReference.getService();
			if (viewerLauncher != null)
				return viewerLauncher;
		}
		IServiceReferenceHolder<JRViewerProviderList> viewerReference = Service.locator().locate(JRViewerProviderList.class).getServiceReference();
		if (viewerReference != null) {
			viewerLauncher = viewerReference.getService();
			s_viewerProviderListReference = viewerReference;
		}
		return viewerLauncher;
	}

	private static IServiceReferenceHolder<JRViewerProvider> s_viewerProviderReference = null;
	
	/**
	 * 
	 * @return {@link JRViewerProvider}
	 */
	public static synchronized JRViewerProvider getViewerProvider() {
		JRViewerProvider viewerLauncher = null;
		if (s_viewerProviderReference != null) {
			viewerLauncher = s_viewerProviderReference.getService();
			if (viewerLauncher != null)
				return viewerLauncher;
		}
		IServiceReferenceHolder<JRViewerProvider> viewerReference = Service.locator().locate(JRViewerProvider.class).getServiceReference();
		if (viewerReference != null) {
			viewerLauncher = viewerReference.getService();
			s_viewerProviderReference = viewerReference;
		}
		return viewerLauncher;
	}	
	
	private WebResourceLoader getWebResourceLoader() {
		if (webResourceLoader == null)
			webResourceLoader = new WebResourceLoader(getLocalDownloadFolder());
		return webResourceLoader; 
	}
	
	private AttachmentResourceLoader getAttachmentResourceLoader() {
		if (attachmentResourceLoader == null)
			attachmentResourceLoader = new AttachmentResourceLoader(getLocalDownloadFolder());
		return attachmentResourceLoader;
	}

	private ClassResourceLoader getClassResourceLoader() {
		if (classResourceLoader == null)
			classResourceLoader = new ClassResourceLoader(getLocalDownloadFolder());
		return classResourceLoader;
	}
	
	private FileResourceLoader getFileResourceLoader() {
		if (fileResourceLoader == null)
			fileResourceLoader = new FileResourceLoader();
		return fileResourceLoader;
	}
	
	private BundleResourceLoader getBundleResourceLoader() {
		if (bundleResourceLoader == null)
			bundleResourceLoader = new BundleResourceLoader(getLocalDownloadFolder());
		return bundleResourceLoader;
	}
	
	/**
     * author alinv
     * @param reportPath
     * @param reportType optional postfix parameter to select a different jasper report file
     * @return File or URL
     */
	protected Object getReport(String reportPath, String reportType) {

		if (!Util.isEmpty(reportType, true)) {
			int cpos = reportPath.lastIndexOf('.');
			int slashPos = Math.max(reportPath.lastIndexOf('/'), reportPath.lastIndexOf('\\'));
			if (cpos > slashPos)
				reportPath = reportPath.substring(0, cpos) + "_" + reportType.trim() + reportPath.substring(cpos);
			else
				log.warning("ReportType ignored because report path has no file extension: " + reportPath);
		}

		return getReport(reportPath);
	}

	/**
	 * author alinv
	 * @param reportPath
	 * @return File or URL
	 */
	protected Object getReport(String reportPath)
	{
		Object report = null;

		// Reports deployment on web server Thanks to Alin Vaida
		if (WebResourceLoader.isWebResourcePath(reportPath)) {
			report = getWebResourceLoader().getReportFile(reportPath);
		} else if (AttachmentResourceLoader.isAttachmentResourcePath(reportPath)) {
			//report file from process attachment
			report = getAttachmentResourceLoader().getReportFile(processInfo, reportPath);
		} else if (reportPath.startsWith("/")) {
			report = new File(reportPath);
		} else if (FileResourceLoader.isFileResourcePath(reportPath)) {
			report = getFileResourceLoader().getReportFile(reportPath);
		} else if (ClassResourceLoader.isClassResourcePath(reportPath)) {
			report = getClassResourceLoader().getResource(reportPath);
		} else if (BundleResourceLoader.isBundleResourcePath(reportPath)) {
			report = getBundleResourceLoader().getResource(reportPath);
		} else {
			report = new File(REPORT_HOME, reportPath);
		}

		return report;
	}
	
	private String getLocalDownloadFolder() {
		String configuredDir = MSysConfig.getValue(SYSCONFIG_DOWNLOAD_DIR);
		String baseDir = !Util.isEmpty(configuredDir, true)
				? configuredDir.trim() : System.getProperty("java.io.tmpdir");
		Path basePath = Path.of(baseDir).toAbsolutePath().normalize();
		Path processPath = basePath.resolve("jasperreport_" + processInfo.getAD_Process_ID()).normalize();
		if (!processPath.startsWith(basePath))
			throw new AdempiereException("Invalid Jasper report cache directory: " + processPath);
		try {
			Files.createDirectories(processPath);
		} catch (IOException e) {
			throw new AdempiereException("Unable to create Jasper report cache directory: " + processPath, e);
		}
		return processPath.toString() + File.separator;
	}
	
    /**
     * Process/Compile report file
     * author rlemeill
     * @param reportFile
     * @return JasperInfo
     */
    protected JasperInfo getJasperInfo(File reportFile) {
        if (reportFile == null || !reportFile.isFile() || !reportFile.canRead())
            throw new AdempiereException("Jasper report file is missing or unreadable: " + reportFile);

        if (log.isLoggable(Level.FINE))
            log.fine("Loading Jasper report: " + reportFile.getAbsolutePath());

        String fileName = reportFile.getName();
        int extensionPosition = fileName.lastIndexOf('.');
        String extension = extensionPosition >= 0
                ? fileName.substring(extensionPosition).toLowerCase(Locale.ROOT) : "";
        String jasperName = extensionPosition >= 0 ? fileName.substring(0, extensionPosition) : fileName;
        File reportDir = reportFile.getAbsoluteFile().getParentFile();
        boolean jasperSource = ".jasper".equals(extension);
        File jasperFile = jasperSource ? reportFile : new File(reportDir, jasperName + ".jasper");
        String cacheKey = jasperFile.toPath().toAbsolutePath().normalize().toString();
        boolean useMemoryCache = !MSysConfig.getBooleanValue(SYSCONFIG_DISABLE_MEMORY_CACHE, false);

        if (useMemoryCache) {
            CachedReport cached = REPORT_CACHE.get(cacheKey);
            if (cached != null && cached.matches(reportFile, jasperFile))
                return new JasperInfo(cached.report, reportDir, jasperName, jasperFile);
        }

        // Lock striping bounds lock memory while ensuring same-report compilation is serialized.
        synchronized (getCompileLock(cacheKey)) {
            // Another thread may have populated the cache while this thread waited.
            if (useMemoryCache) {
                CachedReport cached = REPORT_CACHE.get(cacheKey);
                if (cached != null && cached.matches(reportFile, jasperFile))
                    return new JasperInfo(cached.report, reportDir, jasperName, jasperFile);
                REPORT_CACHE.remove(cacheKey); // remove stale/corrupt metadata before attempting reload
            }

            JasperReport jasperReport = loadOrCompile(reportFile, jasperFile, jasperSource);
            if (jasperReport == null)
                throw new AdempiereException("Unable to load or compile Jasper report: " + reportFile);

            if (useMemoryCache && reportFile.isFile() && jasperFile.isFile())
                REPORT_CACHE.put(cacheKey, new CachedReport(jasperReport, reportFile, jasperFile));

            return new JasperInfo(jasperReport, reportDir, jasperName, jasperFile);
        }
    }

    /**
     * Load a compiled report or compile its JRXML source when missing, outdated, or corrupt.
     * This method must be called while holding the corresponding compile lock.
     */
    private JasperReport loadOrCompile(File reportFile, File jasperFile, boolean jasperSource) {
        if (jasperSource) {
            try {
                return (JasperReport) JRLoader.loadObjectFromFile(jasperFile.getAbsolutePath());
            } catch (JRException e) {
                throw new AdempiereException("Cannot load compiled Jasper report " + jasperFile, e);
            }
        }

        if (jasperFile.isFile() && reportFile.lastModified() == jasperFile.lastModified()) {
            if (log.isLoggable(Level.FINE))
                log.fine("Using compiled Jasper report: " + jasperFile.getAbsolutePath());
            try {
                return (JasperReport) JRLoader.loadObjectFromFile(jasperFile.getAbsolutePath());
            } catch (JRException e) {
                // A corrupt/incompatible .jasper should be rebuilt from JRXML.
                log.log(Level.WARNING, "Cannot load compiled report; recompiling " + jasperFile, e);
            }
        }
        return compileReport(reportFile, jasperFile);
    }

    protected JasperInfo getJasperInfo(URL reportURL) {
    	try {
			JasperReport jasperReport = (JasperReport)JRLoader.loadObject(reportURL);
			return new JasperInfo( jasperReport, null, jasperReport.getName(), null);
		} catch (JRException e) {
			log.log(Level.SEVERE, e.getMessage(), e);
		}
    	return null;
    }
    
    /**
     * Load Process Parameters into given params map
     * @param AD_PInstance_ID
     * @param params
     * @param trxName
     */
    private void addProcessParameters(int AD_PInstance_ID, Map<String, Object> params, String trxName)
    {
        final StringBuilder sql = new StringBuilder("SELECT ")
        				.append(" ").append(X_AD_PInstance_Para.COLUMNNAME_ParameterName)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_String)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_String_To)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_Number)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_Number_To)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_Date)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_P_Date_To)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_Info)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_Info_To)
        				.append(",").append(X_AD_PInstance_Para.COLUMNNAME_IsNotClause)
        				.append(" FROM ").append(X_AD_PInstance_Para.Table_Name)
        				.append(" WHERE ").append(X_AD_PInstance_Para.COLUMNNAME_AD_PInstance_ID+"=?");
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try
        {
            pstmt = DB.prepareStatement(sql.toString(), ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY, trxName);
            pstmt.setInt(1, AD_PInstance_ID);
            rs = pstmt.executeQuery();
            while (rs.next())
            {
                String name = rs.getString(1);
                String pStr = rs.getString(2);
                String pStrTo = rs.getString(3);
                BigDecimal pNum = rs.getBigDecimal(4);
                BigDecimal pNumTo = rs.getBigDecimal(5);

                Timestamp pDate = rs.getTimestamp(6);
                Timestamp pDateTo = rs.getTimestamp(7);
                if (pStr != null) {
                    if (pStrTo!=null) {
                        params.put( name+"1", pStr);
                        params.put( name+"2", pStrTo);
                    } else {
                        params.put( name, pStr);
                    }
                } else if (pDate != null) {
                    if (pDateTo!=null) {
                        params.put( name+"1", pDate);
                        params.put( name+"2", pDateTo);
                    } else {
                        params.put( name, pDate);
                    }
                } else if (pNum != null) {
                	if (name.endsWith("_ID")) {
                		if (pNumTo!=null) {
	                        params.put( name+"1", pNum.intValue());
	                        params.put( name+"2", pNumTo.intValue());
	                    } else {
	                        params.put( name, pNum.intValue());
	                    }
                	} else {
	                    if (pNumTo!=null) {
	                        params.put( name+"1", pNum);
	                        params.put( name+"2", pNumTo);
	                    } else {
	                        params.put( name, pNum);
	                    }
                	}
                }
                //
                // Add parameter info - teo_sarca FR [ 2581145 ]
                String info = rs.getString(8);
                String infoTo = rs.getString(9);
                String isNotClause = rs.getString(10);
        		params.put(name+"_Info1", (info != null ? info : ""));
        		params.put(name+"_Info2", (infoTo != null ? infoTo : ""));
        		params.put(name+"_NOT", isNotClause);
            }
        }
        catch (SQLException e)
        {
            throw new DBException(e, sql.toString());
        }
        finally
        {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        }
    }

    private void addProcessInfoParameters(Map<String, Object> params, ProcessInfoParameter[] para)
    {
    	if (para != null) {
			for (int i = 0; i < para.length; i++) {
				if (para[i].getParameter_To() == null) {
					if (para[i].getParameterName().endsWith("_ID") && para[i].getParameter() instanceof BigDecimal) {
						params.put(para[i].getParameterName(), ((BigDecimal)para[i].getParameter()).intValue());
					} else {
						params.put(para[i].getParameterName(), para[i].getParameter());
					}
				} else {
					// range - from
					if (para[i].getParameterName().endsWith("_ID") && para[i].getParameter() != null && para[i].getParameter() instanceof BigDecimal) {
		                params.put( para[i].getParameterName()+"1", ((BigDecimal)para[i].getParameter()).intValue());
					} else {
		                params.put( para[i].getParameterName()+"1", para[i].getParameter());
					}
					// range - to
					if (para[i].getParameterName().endsWith("_ID") && para[i].getParameter_To() instanceof BigDecimal) {
		                params.put( para[i].getParameterName()+"2", ((BigDecimal)para[i].getParameter_To()).intValue());
					} else {
		                params.put( para[i].getParameterName()+"2", para[i].getParameter_To());
					}
				}
			}
    	}
	}

    /**
     * @author rlemeill
     * @param reportFile
     * @param jasperFile
     * @return compiled JasperReport
     */
    private JasperReport compileReport(File reportFile, File jasperFile)
    {
        Path temporaryCompiledFile = null;
        try {
            Path targetPath = jasperFile.toPath().toAbsolutePath().normalize();
            Path targetDirectory = targetPath.getParent();
            if (targetDirectory == null)
                throw new IOException("Compiled report has no parent directory: " + targetPath);
            Files.createDirectories(targetDirectory);
            temporaryCompiledFile = Files.createTempFile(targetDirectory, "jasper-compile-", ".tmp");

            JasperCompileManager manager = JasperCompileManager.getInstance(jasperReportContext);
            manager.compileToFile(reportFile.getAbsolutePath(), temporaryCompiledFile.toString());
            temporaryCompiledFile.toFile().setLastModified(reportFile.lastModified());

            try {
                Files.move(temporaryCompiledFile, targetPath,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException e) {
                Files.move(temporaryCompiledFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            temporaryCompiledFile = null;
            jasperFile.setLastModified(reportFile.lastModified());
            return (JasperReport) JRLoader.loadObject(jasperFile);
        } catch (Exception e) {
            throw e instanceof AdempiereException
                    ? (AdempiereException) e
                    : new AdempiereException("Unable to compile Jasper report: " + reportFile, e);
        } finally {
            if (temporaryCompiledFile != null) {
                try {
                    Files.deleteIfExists(temporaryCompiledFile);
                } catch (IOException e) {
                    log.log(Level.WARNING, "Unable to delete temporary compiled Jasper file: " + temporaryCompiledFile, e);
                }
            }
        }
    }

    /**
     * @author rlemeill
     * @param ProcessInfo
     * @return ReportInfo
     */
    private ReportInfo getReportInfo(ProcessInfo pi, String trxName)
    {
        MProcess process = MProcess.get(pi.getAD_Process_ID());
        if (process == null)
            throw new AdempiereException("Process not found: " + pi.getAD_Process_ID());
        String path = process.getJasperReport();
        boolean isPrintPreview = pi.isPrintPreview();
        boolean directPrint = process.isDirectPrint()
                && !Ini.isPropertyBool(Ini.P_PRINTPREVIEW) && !isPrintPreview;
        return new ReportInfo(path, directPrint);
    }

    private static class ReportInfo {
        private String reportFilePath;
        private boolean directPrint;

        public ReportInfo(String reportFilePath, boolean directPrint) {
            this.reportFilePath = reportFilePath;
            this.directPrint = directPrint;
        }

        public String getReportFilePath() {
            return reportFilePath;
        }

        public boolean isDirectPrint() {
            return directPrint;
        }
    }

    /** Immutable metadata for one in-memory JasperReport cache entry. */
    private static final class CachedReport {
        private final JasperReport report;
        private final long sourceModified;
        private final long sourceLength;
        private final long jasperModified;
        private final long jasperLength;

        private CachedReport(JasperReport report, File sourceFile, File jasperFile) {
            this.report = report;
            this.sourceModified = sourceFile.lastModified();
            this.sourceLength = sourceFile.length();
            this.jasperModified = jasperFile.lastModified();
            this.jasperLength = jasperFile.length();
        }

        private boolean matches(File sourceFile, File jasperFile) {
            return sourceFile.isFile() && jasperFile.isFile()
                    && sourceFile.lastModified() == sourceModified
                    && sourceFile.length() == sourceLength
                    && jasperFile.lastModified() == jasperModified
                    && jasperFile.length() == jasperLength;
        }
    }

    public static class JasperInfo implements Serializable
    {
		/**
		 * generated serial id
		 */
		private static final long serialVersionUID = -1208951101124159422L;
		private JasperReport jasperReport;
        private File reportDir;
        private String jasperName;
        private File jasperFile;

        public JasperInfo(JasperReport jasperReport, File reportDir, String jasperName, File jasperFile) {
            this.jasperReport = jasperReport;
            this.reportDir = reportDir;
            this.jasperName = jasperName;
            this.jasperFile = jasperFile;
        }

        public JasperReport getJasperReport() {
            return jasperReport;
        }

        public File getReportDir() {
            return reportDir;
        }

        public String getJasperName() {
            return jasperName;
        }

        public File getJasperFile() {
            return jasperFile;
        }
    }

	@Override
	public void setProcessUI(IProcessUI processUI) {
		m_processUI = processUI;
	}

}

package com.example.network

import com.example.model.LanguageQuickSample
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8

enum class MlRuntimeTarget(
  val baseUrl: String,
  val judge0Id: Int,
  val versionLabel: String,
  val shortTag: String
) {
  STANDARD_PYTHON_CE(
    baseUrl = "https://ce.judge0.com/",
    judge0Id = 113,
    versionLabel = "Python (3.14.0)",
    shortTag = "Standard Python 3.14"
  ),
  EXTRA_CE_PYTHON_ML_312(
    baseUrl = "https://extra-ce.judge0.com/",
    judge0Id = 31,
    versionLabel = "Python for ML (3.12.5)",
    shortTag = "Python for ML 3.12"
  ),
  EXTRA_CE_PYTHON_ML_311_DL(
    baseUrl = "https://extra-ce.judge0.com/",
    judge0Id = 25,
    versionLabel = "Python for ML (3.11.2 • TF/PyTorch)",
    shortTag = "Python for ML 3.11 (DL)"
  )
}

enum class MlLibraryAvailability(val badgeLabel: String) {
  VERIFIED_CLOUD("Verified Cloud"),
  VERIFIED_LIGHTWEIGHT("Verified (Lightweight Models)"),
  LOCAL_OR_CUSTOM_ENV("Custom Env / pip")
}

data class MlPythonLibraryInfo(
  val displayName: String,
  val rootModule: String,
  val additionalModules: Set<String> = emptySet(),
  val verifiedVersion: String,
  val availability: MlLibraryAvailability,
  val pipCommand: String,
  val environmentNote: String,
  val requiresExtraCeRuntime: Boolean = true
) {
  fun matchesModule(moduleName: String): Boolean {
    val clean = moduleName.trim().lowercase()
    return clean == rootModule || clean in additionalModules
  }
}

data class MlPythonCodeAnalysis(
  val detectedLibraries: List<MlPythonLibraryInfo>,
  val detectedModules: Set<String>,
  val targetRuntime: MlRuntimeTarget
) {
  val requiresMlRuntime: Boolean
    get() = targetRuntime != MlRuntimeTarget.STANDARD_PYTHON_CE

  val summaryBadgeText: String
    get() = if (!requiresMlRuntime) {
      if (detectedLibraries.isNotEmpty()) {
        val libs = detectedLibraries.joinToString(", ") { it.displayName }
        "${targetRuntime.shortTag} • $libs"
      } else {
        "Standard Python (${targetRuntime.shortTag})"
      }
    } else {
      val libs = detectedLibraries.joinToString(", ") { it.displayName }
      "${targetRuntime.shortTag} • $libs"
    }
}

data class GeneratedPlotImage(
  val id: String,
  val index: Int,
  val title: String,
  val widthPx: Int,
  val heightPx: Int,
  val pngBase64: String,
  val mimeType: String = UniversalGraphRenderingEngine.MIME_TYPE_PNG
) {
  val approximateSizeKb: Int
    get() = (((pngBase64.length * 3) / 4) / 1024).coerceAtLeast(1)
}

data class GeneratedPlotlyChart(
  val id: String,
  val index: Int,
  val title: String,
  val figureJson: String
) {
  val approximateSizeKb: Int
    get() = (figureJson.length / 1024).coerceAtLeast(1)
}

data class GeneratedDataTable(
  val id: String,
  val index: Int,
  val title: String,
  val columns: List<String>,
  val rows: List<List<String>>,
  val totalRows: Int,
  val totalCols: Int,
  val truncated: Boolean = false
)

data class ExtractedPlotOutput(
  val cleanStdout: String,
  val plots: List<GeneratedPlotImage>,
  val plotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val dataTables: List<GeneratedDataTable> = emptyList(),
  val plotErrorMessage: String = ""
)

@JsonClass(generateAdapter = true)
internal data class DataTableWirePayload(
  val title: String? = null,
  val columns: List<String>? = null,
  val rows: List<List<String>>? = null,
  val totalRows: Int? = null,
  val totalCols: Int? = null,
  val truncated: Boolean? = null
)

object PythonMlExecutionSupport {
  const val EXTRA_CE_BASE_URL = "https://extra-ce.judge0.com/"
  const val CORE_ML_PIP_COMMAND =
    "pip install numpy pandas scipy matplotlib seaborn plotly scikit-learn openpyxl"
  const val FULL_ML_DL_PIP_COMMAND =
    "pip install numpy pandas scipy statsmodels matplotlib seaborn plotly scikit-learn openpyxl torch tensorflow"
  const val PLOT_MARKER_PREFIX = "__PBRAIN_PLOT_PNG__:"
  const val PLOT_ERROR_MARKER_PREFIX = "__PBRAIN_PLOT_ERR__:"
  const val PLOTLY_MARKER_PREFIX = "__PBRAIN_PLOTLY_JSON__:"
  const val TABLE_MARKER_PREFIX = "__PBRAIN_TABLE_JSON__:"
  const val MAX_CAPTURED_PLOTS = 8
  const val MAX_CAPTURED_PLOTLY_CHARTS = 8
  const val MAX_CAPTURED_TABLES = 8
  private const val MAX_PLOTLY_JSON_CHARS = 1_500_000

  private val tableMoshi: Moshi by lazy {
    Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  }
  private val tableAdapter by lazy {
    tableMoshi.adapter(DataTableWirePayload::class.java)
  }

  val supportedLibraries: List<MlPythonLibraryInfo>
    get() = PythonDataAnalysisCatalog.supportedLibraries

  val datasetLoadingGuides: List<Pair<String, String>>
    get() = PythonDataAnalysisCatalog.datasetLoadingGuides

  val verifiedMlSamples: List<LanguageQuickSample>
    get() = PythonDataAnalysisCatalog.verifiedMlSamples

  private val moduleToPipOverrides = mapOf(
    "sklearn" to "scikit-learn",
    "cv2" to "opencv-python",
    "pil" to "pillow",
    "yaml" to "pyyaml",
    "bs4" to "beautifulsoup4"
  )

  fun analyzePythonCode(code: String): MlPythonCodeAnalysis {
    val importedModules = extractImportedRootModules(code)
    val matchedLibraries = supportedLibraries.filter { lib ->
      importedModules.any { mod -> lib.matchesModule(mod) }
    }
    val extraCeLibs = matchedLibraries.filter { it.requiresExtraCeRuntime }
    val usesDeepLearningCpuRuntime = extraCeLibs.any {
      it.rootModule == "tensorflow" || it.rootModule == "torch"
    }
    val target = when {
      usesDeepLearningCpuRuntime -> MlRuntimeTarget.EXTRA_CE_PYTHON_ML_311_DL
      extraCeLibs.isNotEmpty() -> MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312
      else -> MlRuntimeTarget.STANDARD_PYTHON_CE
    }
    return MlPythonCodeAnalysis(
      detectedLibraries = matchedLibraries,
      detectedModules = importedModules,
      targetRuntime = target
    )
  }

  fun requiresMlRuntime(code: String): Boolean = analyzePythonCode(code).requiresMlRuntime

  private val pandasPlotCallRegex = Regex(
    """\.\s*(?:plot|hist|boxplot|pie)\s*\(|\bscatter_matrix\s*\("""
  )

  fun usesMatplotlibPlotting(code: String): Boolean {
    val modules = extractImportedRootModules(code)
    if ("matplotlib" in modules ||
      "seaborn" in modules ||
      "pylab" in modules ||
      "mpl_toolkits" in modules
    ) {
      return true
    }
    return "pandas" in modules && pandasPlotCallRegex.containsMatchIn(stripPythonComments(code))
  }

  fun usesPlotlyPlotting(code: String): Boolean {
    val modules = extractImportedRootModules(code)
    return "plotly" in modules
  }

  fun usesPandasDataFrames(code: String): Boolean {
    val modules = extractImportedRootModules(code)
    return "pandas" in modules
  }

  /**
   * Wraps Python scripts that import Matplotlib / Seaborn / PyLab, Plotly, or Pandas in an
   * isolated runner preserving exact user traceback line numbers (`File "main.py", line N`),
   * forcing a headless Agg backend (`MPLBACKEND=Agg`), capturing Matplotlib/Seaborn/Pandas PNG plots
   * (including explicit `savefig()` outputs), interactive Plotly JSON charts, and Pandas DataFrame
   * tables without disturbing normal stdout, and cleaning up temporary plot files afterwards.
   */
  fun preparePythonSourceForExecution(code: String): String {
    val wrapMpl = usesMatplotlibPlotting(code)
    val wrapPlotly = usesPlotlyPlotting(code)
    val wrapPandas = usesPandasDataFrames(code)
    if (!wrapMpl && !wrapPlotly && !wrapPandas) return code

    val userCodeBase64 = code.encodeUtf8().base64()
    return buildString {
      appendLine("import io as _pb_io, base64 as _pb_b64, sys as _pb_sys, builtins as _pb_builtins, os as _pb_os, glob as _pb_glob, tempfile as _pb_tempfile")
      if (wrapMpl) {
        appendLine("_pb_os.environ[\"MPLBACKEND\"] = \"Agg\"")
        appendLine("_pb_os.environ.pop(\"DISPLAY\", None)")
      }
      appendLine("_pb_orig_print = _pb_builtins.print")
      appendLine("_pb_orig_displayhook = _pb_sys.displayhook")
      appendLine("_pb_plots_emitted = 0")
      appendLine("_PB_MAX_PLOTS = $MAX_CAPTURED_PLOTS")
      appendLine("_pb_mpl_seen = set()")
      appendLine("_pb_plot_errors = []")
      appendLine("_pb_plotly_emitted = 0")
      appendLine("_PB_MAX_PLOTLY = $MAX_CAPTURED_PLOTLY_CHARTS")
      appendLine("_pb_plotly_seen = set()")
      appendLine("_pb_tables_emitted = 0")
      appendLine("_PB_MAX_TABLES = $MAX_CAPTURED_TABLES")
      appendLine("_pb_plt = None")
      appendLine("_pb_go = None")
      appendLine("_pb_pd = None")
      if (wrapMpl) {
        appendLine("_pb_wd_pngs_before = set(_pb_glob.glob(\"*.png\"))")
        appendLine("_pb_tmp_pngs_before = set(_pb_glob.glob(_pb_os.path.join(_pb_tempfile.gettempdir(), \"*.png\")))")
      }

      if (wrapMpl) {
        append(buildMatplotlibWrapperBlock())
      }
      if (wrapPlotly) {
        append(buildPlotlyWrapperBlock())
      }
      if (wrapPandas) {
        append(buildPandasWrapperBlock())
      }

      appendLine("""_pb_user_src = _pb_b64.b64decode("$userCodeBase64").decode("utf-8")""")
      appendLine("""_pb_globs = {"__name__": "__main__", "__file__": "main.py"}""")
      if (wrapPandas || wrapPlotly) {
        appendLine("def _pb_display(*_pb_objs):")
        appendLine("    for _pb_o in _pb_objs:")
        appendLine("        if _pb_go is not None and isinstance(_pb_o, _pb_go.Figure):")
        appendLine("            _pb_emit_plotly(_pb_o)")
        appendLine("        elif _pb_pd is not None and isinstance(_pb_o, _pb_pd.DataFrame):")
        appendLine("            _pb_emit_table(_pb_o)")
        appendLine("            _pb_orig_print(_pb_o)")
        appendLine("        else:")
        appendLine("            _pb_orig_print(_pb_o)")
        appendLine("""_pb_globs["display"] = _pb_display""")
      }

      appendLine("try:")
      appendLine("""    _pb_code_obj = compile(_pb_user_src, "main.py", "exec")""")
      appendLine("    exec(_pb_code_obj, _pb_globs, _pb_globs)")
      appendLine("finally:")
      appendLine("    _pb_builtins.print = _pb_orig_print")
      appendLine("    _pb_sys.displayhook = _pb_orig_displayhook")
      if (wrapMpl) {
        appendLine("    if _pb_plt is not None:")
        appendLine("        try:")
        appendLine("            for _pb_num in list(_pb_plt.get_fignums()):")
        appendLine("                _pb_fig = _pb_plt.figure(_pb_num)")
        appendLine("                _pb_emit_fig(_pb_fig)")
        appendLine("                _pb_orig_plt_close(_pb_fig)")
        appendLine("        except Exception as _pb_fin_err:")
        appendLine("            _pb_plot_errors.append(f\"Matplotlib finalize error: {_pb_fin_err}\")")
        appendLine("    try:")
        appendLine("        _pb_wd_pngs_after = sorted(set(_pb_glob.glob(\"*.png\")) - _pb_wd_pngs_before)")
        appendLine("        _pb_tmp_pngs_after = sorted(set(_pb_glob.glob(_pb_os.path.join(_pb_tempfile.gettempdir(), \"*.png\"))) - _pb_tmp_pngs_before)")
        appendLine("        if _pb_plots_emitted == 0:")
        appendLine("            for _pb_png_path in (_pb_wd_pngs_after + _pb_tmp_pngs_after):")
        appendLine("                if _pb_plots_emitted >= _PB_MAX_PLOTS:")
        appendLine("                    break")
        appendLine("                _pb_emit_png_file(_pb_png_path)")
        appendLine("        for _pb_tmp_png in _pb_tmp_pngs_after:")
        appendLine("            try:")
        appendLine("                _pb_os.remove(_pb_tmp_png)")
        appendLine("            except Exception:")
        appendLine("                pass")
        appendLine("    except Exception:")
        appendLine("        pass")
      }
      if (wrapPlotly) {
        appendLine("    if _pb_go is not None:")
        appendLine("        try:")
        appendLine("            for _pb_k, _pb_v in list(_pb_globs.items()):")
        appendLine("                if isinstance(_pb_k, str) and _pb_k.startswith('_'):")
        appendLine("                    continue")
        appendLine("                if isinstance(_pb_v, _pb_go.Figure) and id(_pb_v) not in _pb_plotly_seen:")
        appendLine("                    _pb_emit_plotly(_pb_v)")
        appendLine("        except Exception:")
        appendLine("            pass")
      }
      if (wrapPandas) {
        appendLine("    if _pb_pd is not None and _pb_tables_emitted == 0 and _pb_plots_emitted == 0 and _pb_plotly_emitted == 0:")
        appendLine("        try:")
        appendLine("            _pb_fallback_dfs = [(k, v) for k, v in _pb_globs.items() if isinstance(k, str) and not k.startswith('_') and isinstance(v, _pb_pd.DataFrame) and not v.empty]")
        appendLine("            for _pb_name, _pb_df in _pb_fallback_dfs[-2:]:")
        appendLine("                _pb_emit_table(_pb_df, title=_pb_name)")
        appendLine("        except Exception:")
        appendLine("            pass")
      }
      if (wrapMpl) {
        appendLine("    if _pb_plot_errors and _pb_plots_emitted == 0:")
        appendLine("        for _pb_err in _pb_plot_errors[:3]:")
        appendLine("            _pb_e_b64 = _pb_b64.b64encode(_pb_err.encode('utf-8')).decode('ascii')")
        appendLine("            _pb_sys.stdout.flush()")
        appendLine("            _pb_orig_print(f\"${PLOT_ERROR_MARKER_PREFIX}{_pb_e_b64}\", flush=True)")
      }
    }
  }

  private fun buildMatplotlibWrapperBlock(): String = """try:
    import matplotlib as _pb_mpl
    _pb_mpl.use("Agg", force=True)
    import matplotlib.pyplot as _pb_plt
    import matplotlib.figure as _pb_mpl_fig_mod
    try:
        _pb_plt.ioff()
    except Exception:
        pass

    _pb_orig_mpl_use = _pb_mpl.use
    _pb_orig_switch_backend = getattr(_pb_plt, "switch_backend", None)
    _pb_gui_backends = {"tkagg", "qt5agg", "qtagg", "wxagg", "macosx", "gtk3agg", "gtk4agg", "webagg", "nbagg"}

    def _pb_safe_use(backend, *args, **kwargs):
        if isinstance(backend, str) and backend.lower().strip() in _pb_gui_backends:
            return _pb_orig_mpl_use("Agg")
        return _pb_orig_mpl_use(backend, *args, **kwargs)

    def _pb_safe_switch_backend(newbackend):
        if isinstance(newbackend, str) and newbackend.lower().strip() in _pb_gui_backends:
            if _pb_orig_switch_backend is not None:
                return _pb_orig_switch_backend("Agg")
            return None
        if _pb_orig_switch_backend is not None:
            return _pb_orig_switch_backend(newbackend)
        return None

    _pb_mpl.use = _pb_safe_use
    if _pb_orig_switch_backend is not None:
        _pb_plt.switch_backend = _pb_safe_switch_backend

    def _pb_fig_has_content(fig):
        return bool(fig.axes or fig.images or fig.lines or fig.patches or fig.texts)

    def _pb_emit_png_bytes(_pb_png, _pb_title="", _pb_w_hint=640, _pb_h_hint=480):
        global _pb_plots_emitted
        if not _pb_png or _pb_plots_emitted >= _PB_MAX_PLOTS:
            return
        if len(_pb_png) < 24 or _pb_png[:8] != b"\x89PNG\r\n\x1a\n":
            _pb_plot_errors.append("Generated Matplotlib output was not a valid PNG image.")
            return
        _pb_plots_emitted += 1
        _pb_w = _pb_w_hint
        _pb_h = _pb_h_hint
        try:
            _pb_w = int.from_bytes(_pb_png[16:20], "big") or _pb_w_hint
            _pb_h = int.from_bytes(_pb_png[20:24], "big") or _pb_h_hint
        except Exception:
            pass
        _pb_t_b64 = _pb_b64.b64encode((_pb_title or f"Figure {_pb_plots_emitted}").encode("utf-8")).decode("ascii")
        _pb_p_b64 = _pb_b64.b64encode(_pb_png).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${PLOT_MARKER_PREFIX}{_pb_plots_emitted}:{_pb_w}x{_pb_h}:{_pb_t_b64}:{_pb_p_b64}", flush=True)

    def _pb_emit_png_file(_pb_path):
        try:
            with open(_pb_path, "rb") as _pb_fp:
                _pb_raw = _pb_fp.read()
            _pb_name = _pb_os.path.splitext(_pb_os.path.basename(_pb_path))[0]
            _pb_emit_png_bytes(_pb_raw, _pb_title=_pb_name)
        except Exception as _pb_file_err:
            _pb_plot_errors.append(f"Failed reading saved plot '{_pb_path}': {_pb_file_err}")

    def _pb_emit_fig(fig):
        if fig is None or id(fig) in _pb_mpl_seen:
            return
        if _pb_plots_emitted >= _PB_MAX_PLOTS:
            return
        if not _pb_fig_has_content(fig):
            return
        _pb_mpl_seen.add(id(fig))
        try:
            fig.patch.set_facecolor("white")
            for _pb_ax in fig.axes:
                _pb_fc = _pb_ax.patch.get_facecolor()
                if _pb_fc is None or (len(_pb_fc) == 4 and _pb_fc[3] == 0):
                    _pb_ax.set_facecolor("white")
        except Exception:
            pass
        try:
            fig.canvas.draw()
        except Exception:
            pass
        _pb_title = ""
        try:
            if getattr(fig, "_suptitle", None) is not None:
                _pb_title = fig._suptitle.get_text().strip()
            if not _pb_title and fig.axes:
                for _pb_ax in fig.axes:
                    _pb_t = _pb_ax.get_title().strip()
                    if _pb_t:
                        _pb_title = _pb_t
                        break
        except Exception:
            _pb_title = ""
        _pb_png = b""
        try:
            _pb_buf = _pb_io.BytesIO()
            fig.savefig(_pb_buf, format="png", dpi=110, bbox_inches="tight", facecolor="white")
            _pb_png = _pb_buf.getvalue()
            _pb_buf.close()
        except Exception as _pb_save_err:
            try:
                _pb_buf_fb = _pb_io.BytesIO()
                fig.savefig(_pb_buf_fb, format="png", dpi=100, facecolor="white")
                _pb_png = _pb_buf_fb.getvalue()
                _pb_buf_fb.close()
            except Exception as _pb_fb_err:
                _pb_plot_errors.append(f"Matplotlib figure render error: {_pb_fb_err or _pb_save_err}")
                _pb_png = b""
        if len(_pb_png) > 900_000:
            try:
                _pb_buf2 = _pb_io.BytesIO()
                fig.savefig(_pb_buf2, format="png", dpi=72, bbox_inches="tight", facecolor="white")
                _pb_png = _pb_buf2.getvalue()
                _pb_buf2.close()
            except Exception:
                pass
        if _pb_png:
            _pb_w = int(round(fig.get_figwidth() * fig.dpi))
            _pb_h = int(round(fig.get_figheight() * fig.dpi))
            _pb_emit_png_bytes(_pb_png, _pb_title=_pb_title, _pb_w_hint=_pb_w, _pb_h_hint=_pb_h)

    _pb_orig_plt_close = _pb_plt.close

    def _pb_wrapped_close(fig=None):
        try:
            if fig is None:
                if _pb_plt.get_fignums():
                    _pb_emit_fig(_pb_plt.gcf())
            elif fig == "all":
                for _pb_num in list(_pb_plt.get_fignums()):
                    _pb_emit_fig(_pb_plt.figure(_pb_num))
            elif isinstance(fig, int):
                if fig in _pb_plt.get_fignums():
                    _pb_emit_fig(_pb_plt.figure(fig))
            elif isinstance(fig, _pb_mpl_fig_mod.Figure):
                _pb_emit_fig(fig)
        except Exception as _pb_close_err:
            _pb_plot_errors.append(f"Matplotlib close/capture error: {_pb_close_err}")
        return _pb_orig_plt_close(fig)

    def _pb_show(*args, **kwargs):
        for _pb_num in list(_pb_plt.get_fignums()):
            _pb_fig = _pb_plt.figure(_pb_num)
            _pb_emit_fig(_pb_fig)
            _pb_orig_plt_close(_pb_fig)

    def _pb_fig_show(self, *args, **kwargs):
        _pb_emit_fig(self)

    _pb_plt.close = _pb_wrapped_close
    _pb_plt.show = _pb_show
    _pb_mpl_fig_mod.Figure.show = _pb_fig_show
except Exception as _pb_init_err:
    _pb_plt = None
    def _pb_emit_png_file(_pb_path):
        pass
    _pb_plot_errors.append(f"Matplotlib initialization error: {_pb_init_err}")
"""

  private fun buildPlotlyWrapperBlock(): String = """try:
    import re as _pb_re
    import plotly.graph_objects as _pb_go
    import plotly.io as _pb_pio
    try:
        _pb_pio.renderers.default = "json"
    except Exception:
        pass

    def _pb_emit_plotly(fig):
        global _pb_plotly_emitted
        if _pb_plotly_emitted >= _PB_MAX_PLOTLY or fig is None:
            return
        if not isinstance(fig, _pb_go.Figure):
            return
        _pb_plotly_seen.add(id(fig))
        _pb_raw_title = ""
        try:
            _pb_raw_title = str(getattr(getattr(fig.layout, "title", None), "text", None) or "")
            _pb_raw_title = _pb_re.sub(r"<[^>]+>", "", _pb_raw_title).strip()
        except Exception:
            _pb_raw_title = ""
        try:
            _pb_fig_json = fig.to_json(validate=False)
        except Exception:
            _pb_fig_json = fig.to_json()
        if not _pb_fig_json or len(_pb_fig_json) > $MAX_PLOTLY_JSON_CHARS:
            return
        _pb_plotly_emitted += 1
        _pb_t_b64 = _pb_b64.b64encode((_pb_raw_title or f"Interactive Chart {_pb_plotly_emitted}").encode("utf-8")).decode("ascii")
        _pb_j_b64 = _pb_b64.b64encode(_pb_fig_json.encode("utf-8")).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${PLOTLY_MARKER_PREFIX}{_pb_plotly_emitted}:{_pb_t_b64}:{_pb_j_b64}", flush=True)

    def _pb_plotly_fig_show(self, *args, **kwargs):
        _pb_emit_plotly(self)

    def _pb_plotly_pio_show(fig, *args, **kwargs):
        _pb_emit_plotly(fig)

    _pb_go.Figure.show = _pb_plotly_fig_show
    _pb_pio.show = _pb_plotly_pio_show
except Exception:
    _pb_go = None
"""

  private fun buildPandasWrapperBlock(): String = """try:
    import json as _pb_json_mod
    import pandas as _pb_pd

    def _pb_cell_str(val):
        try:
            if val is None or (isinstance(val, float) and _pb_pd.isna(val)):
                return "NaN"
            if isinstance(val, float):
                return f"{val:.4g}"
            s = str(val)
            return s if len(s) <= 60 else (s[:57] + "...")
        except Exception:
            return str(val)[:60]

    def _pb_emit_table(df, title=""):
        global _pb_tables_emitted
        if _pb_tables_emitted >= _PB_MAX_TABLES or df is None or not isinstance(df, _pb_pd.DataFrame):
            return
        _pb_total_r, _pb_total_c = df.shape
        _pb_max_r = 50
        _pb_max_c = 15
        _pb_sub = df.iloc[:_pb_max_r, :_pb_max_c]
        _pb_include_idx = (not isinstance(df.index, _pb_pd.RangeIndex)) or (df.index.name is not None) or (df.index.start != 0) or (df.index.step != 1)
        _pb_cols = []
        if _pb_include_idx:
            _pb_cols.append(str(df.index.name) if df.index.name is not None else "index")
        _pb_cols.extend([str(c) for c in _pb_sub.columns.tolist()])
        _pb_rows = []
        for _pb_idx_val, (_, _pb_row) in zip(_pb_sub.index.tolist(), _pb_sub.iterrows()):
            _pb_r = []
            if _pb_include_idx:
                _pb_r.append(_pb_cell_str(_pb_idx_val))
            for _pb_cell in _pb_row.tolist():
                _pb_r.append(_pb_cell_str(_pb_cell))
            _pb_rows.append(_pb_r)
        _pb_tables_emitted += 1
        _pb_payload = {
            "title": (title or f"DataFrame {_pb_tables_emitted}").strip(),
            "columns": _pb_cols,
            "rows": _pb_rows,
            "totalRows": int(_pb_total_r),
            "totalCols": int(_pb_total_c),
            "truncated": bool(_pb_total_r > _pb_max_r or _pb_total_c > _pb_max_c),
        }
        _pb_j_b64 = _pb_b64.b64encode(_pb_json_mod.dumps(_pb_payload, ensure_ascii=False).encode("utf-8")).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${TABLE_MARKER_PREFIX}{_pb_tables_emitted}:{_pb_j_b64}", flush=True)

    def _pb_wrapped_print(*args, **kwargs):
        _pb_pending_label = ""
        for _pb_arg in args:
            if isinstance(_pb_arg, str):
                _pb_s = _pb_arg.strip()
                if _pb_s and "\n" not in _pb_s and len(_pb_s) <= 64:
                    _pb_pending_label = _pb_s.rstrip(":")
            elif isinstance(_pb_arg, _pb_pd.DataFrame):
                try:
                    _pb_emit_table(_pb_arg, _pb_pending_label)
                except Exception:
                    pass
                _pb_pending_label = ""
        return _pb_orig_print(*args, **kwargs)

    def _pb_wrapped_displayhook(val):
        if isinstance(val, _pb_pd.DataFrame):
            try:
                _pb_emit_table(val)
            except Exception:
                pass
        return _pb_orig_displayhook(val)

    _pb_builtins.print = _pb_wrapped_print
    _pb_sys.displayhook = _pb_wrapped_displayhook
except Exception:
    _pb_pd = None
"""

  fun extractPlotsFromStdout(rawStdout: String): ExtractedPlotOutput {
    return UniversalGraphRenderingEngine.extractVisualOutput(
      language = com.example.model.CompilerLanguage.PYTHON,
      rawStdout = rawStdout
    )
  }

  internal fun parsePlotlyMarkerLineInternal(line: String, fallbackIndex: Int): GeneratedPlotlyChart? {
    val payload = line.removePrefix(PLOTLY_MARKER_PREFIX)
    val parts = payload.split(':', limit = 3)
    if (parts.size < 3) return null
    val index = parts[0].toIntOrNull() ?: fallbackIndex
    val title = parts[1].decodeBase64()?.utf8()?.trim().orEmpty().ifBlank { "Interactive Chart $index" }
    val json = parts[2].trim().decodeBase64()?.utf8()?.trim().orEmpty()
    if (!json.startsWith("{") || json.length > MAX_PLOTLY_JSON_CHARS) return null
    return GeneratedPlotlyChart(
      id = "plotly_${index}_${json.length}_${json.hashCode()}",
      index = index,
      title = title,
      figureJson = json
    )
  }

  internal fun parseTableMarkerLineInternal(line: String, fallbackIndex: Int): GeneratedDataTable? {
    val payload = line.removePrefix(TABLE_MARKER_PREFIX)
    val parts = payload.split(':', limit = 2)
    if (parts.size < 2) return null
    val index = parts[0].toIntOrNull() ?: fallbackIndex
    val json = parts[1].trim().decodeBase64()?.utf8()?.trim().orEmpty()
    if (!json.startsWith("{")) return null
    val parsed = runCatching { tableAdapter.fromJson(json) }.getOrNull() ?: return null
    val cols = parsed.columns.orEmpty()
    val rows = parsed.rows.orEmpty()
    if (cols.isEmpty() && rows.isEmpty()) return null
    val title = parsed.title?.trim().orEmpty().ifBlank { "DataFrame $index" }
    return GeneratedDataTable(
      id = "table_${index}_${json.hashCode()}",
      index = index,
      title = title,
      columns = cols,
      rows = rows,
      totalRows = parsed.totalRows ?: rows.size,
      totalCols = parsed.totalCols ?: cols.size,
      truncated = parsed.truncated ?: false
    )
  }

  internal fun extractImportedRootModules(code: String): Set<String> {
    if (code.isBlank()) return emptySet()
    val found = linkedSetOf<String>()
    val importLineRegex = Regex("""^\s*import\s+(.+)$""")
    val fromLineRegex = Regex("""^\s*from\s+([A-Za-z_][A-Za-z0-9_]*)(?:\.[A-Za-z0-9_]+)*\s+import\b""")

    val strippedLines = stripPythonComments(code).lines()
    for (rawLine in strippedLines) {
      val trimmed = rawLine.trim()
      if (trimmed.isEmpty()) continue
      val statements = trimmed.split(';')
      for (stmt in statements) {
        val cleanStmt = stmt.trim()
        val fromMatch = fromLineRegex.find(cleanStmt)
        if (fromMatch != null) {
          found += fromMatch.groupValues[1].lowercase()
          continue
        }
        val importMatch = importLineRegex.find(cleanStmt)
        if (importMatch != null) {
          val clause = importMatch.groupValues[1]
          clause.split(',').forEach { part ->
            val pkg = part.trim()
              .substringBefore(" as ")
              .substringBefore('.')
              .trim()
            if (pkg.isNotEmpty() && (pkg[0].isLetter() || pkg[0] == '_')) {
              found += pkg.lowercase()
            }
          }
        }
      }
    }
    return found
  }

  fun formatMlPythonError(
    rawError: String,
    code: String,
    statusDescription: String = ""
  ): String {
    val trimmed = rawError.trim()
    val analysis = analyzePythonCode(code)
    val hints = mutableListOf<String>()

    val missingMatch = Regex("""(?:No module named|Missing optional dependency)\s+['"]([A-Za-z0-9_.-]+)['"]""").find(trimmed)
    if (missingMatch != null) {
      val missingRoot = missingMatch.groupValues[1].substringBefore('.').trim()
      val pipPkg = moduleToPipOverrides[missingRoot.lowercase()] ?: missingRoot
      if (missingRoot.equals("statsmodels", ignoreCase = true)) {
        hints += "Missing Library Note: 'statsmodels' is not pre-installed on the public extra-ce.judge0.com sandbox. " +
          "Run locally or on a custom Judge0 backend with: pip install statsmodels. " +
          "On cloud, you can use scipy.stats (linregress, ttest_ind, chi2_contingency) or sklearn.linear_model.LinearRegression."
      } else if (missingRoot.equals("xlrd", ignoreCase = true)) {
        hints += "Excel Format Hint: Legacy '.xls' requires xlrd. Save/load modern '.xlsx' workbooks with engine='openpyxl' (pre-installed 3.1.5)."
      } else {
        hints += "Missing Library Hint: '$missingRoot' is not installed in this cloud sandbox. " +
          "Install locally with: pip install $pipPkg"
      }
      hints += "Verified Cloud Data Analysis Stack: NumPy, Pandas, SciPy, Matplotlib, Seaborn, Plotly, Scikit-learn, OpenPyXL, CSV, JSON (plus PyTorch & TensorFlow)."
    } else if (trimmed.contains("URLError", ignoreCase = true) ||
      trimmed.contains("NameResolutionError", ignoreCase = true) ||
      trimmed.contains("Temporary failure in name resolution", ignoreCase = true) ||
      trimmed.contains("fetch_openml", ignoreCase = true)
    ) {
      hints += "Dataset Network Restriction: External internet downloads are disabled in the cloud sandbox. " +
        "Load built-in datasets via sklearn.datasets, embed CSV/JSON with io.StringIO, write .xlsx/.csv files to /tmp/, " +
        "or paste CSV rows into Custom Input (stdin)."
    } else if (trimmed.contains("FileNotFoundError", ignoreCase = true)) {
      hints += "Dataset File Hint: Local device files are not mounted in the cloud sandbox. " +
        "Use pd.read_csv(io.StringIO(...)), pass CSV text in Custom Input (stdin), or read/write Excel/CSV files in /tmp/."
    } else if (trimmed.contains("X11", ignoreCase = true) ||
      trimmed.contains("no display name", ignoreCase = true) ||
      trimmed.contains("cannot connect to X server", ignoreCase = true) ||
      trimmed.contains("DISPLAY", ignoreCase = false)
    ) {
      hints += "Headless Graphics Hint: PBrain runs Matplotlib with the non-interactive 'Agg' backend (no X11/Tk GUI). " +
        "Avoid calling interactive GUI toolkits (TkAgg/QtAgg); use plt.show() or fig.savefig() and PBrain renders the PNG automatically."
    } else if (trimmed.contains("unable to open display", ignoreCase = true) ||
      trimmed.contains("x11", ignoreCase = true) ||
      trimmed.contains("display environment variable", ignoreCase = true) ||
      trimmed.contains("_tkinter", ignoreCase = true) ||
      trimmed.contains("tkinter", ignoreCase = true)
    ) {
      hints += "Headless Graphics Hint: PBrain runs Matplotlib with the non-interactive 'Agg' backend because cloud sandboxes have no X11/GUI display. Use plt.show() or fig.savefig('out.png') instead of GUI backends."
    } else if (analysis.requiresMlRuntime && (
        trimmed.contains("status 137", ignoreCase = true) ||
          trimmed.contains("MemoryError", ignoreCase = true) ||
          trimmed.contains("Killed", ignoreCase = true) ||
          statusDescription.contains("Time Limit Exceeded", ignoreCase = true)
        )
    ) {
      hints += "ML Sandbox Resource Limit: Heavy models, Kaleido Chromium exports, or huge datasets can exceed the 256 MB memory " +
        "or CPU time limit. Try smaller arrays/fewer epochs (or fig.show() instead of fig.to_image()), or run locally with: $FULL_ML_DL_PIP_COMMAND"
    }

    if (hints.isEmpty()) return trimmed
    return buildString {
      if (trimmed.isNotEmpty()) {
        append(trimmed)
        append("\n\n")
      }
      append(hints.joinToString("\n"))
    }
  }

  private fun stripPythonCommentsAndStrings(code: String): String {
    val out = StringBuilder(code.length)
    var i = 0
    val n = code.length
    while (i < n) {
      val ch = code[i]
      when {
        ch == '#' -> {
          while (i < n && code[i] != '\n') {
            out.append(' ')
            i++
          }
        }
        (ch == '"' || ch == '\'') && i + 2 < n && code[i + 1] == ch && code[i + 2] == ch -> {
          val q = ch
          out.append("   ")
          i += 3
          while (i < n) {
            if (code[i] == '\\' && i + 1 < n) {
              out.append("  ")
              i += 2
              continue
            }
            if (code[i] == q && i + 2 < n && code[i + 1] == q && code[i + 2] == q) {
              out.append("   ")
              i += 3
              break
            }
            out.append(if (code[i] == '\n') '\n' else ' ')
            i++
          }
        }
        ch == '"' || ch == '\'' -> {
          val q = ch
          out.append(' ')
          i++
          while (i < n) {
            if (code[i] == '\\' && i + 1 < n) {
              out.append("  ")
              i += 2
              continue
            }
            val c = code[i]
            out.append(if (c == '\n') '\n' else ' ')
            i++
            if (c == q || c == '\n') break
          }
        }
        else -> {
          out.append(ch)
          i++
        }
      }
    }
    return out.toString()
  }

  private fun stripPythonComments(code: String): String {
    val out = StringBuilder(code.length)
    var i = 0
    val n = code.length
    while (i < n) {
      val ch = code[i]
      when {
        ch == '#' -> {
          while (i < n && code[i] != '\n') {
            out.append(' ')
            i++
          }
        }
        (ch == '"' || ch == '\'') && i + 2 < n && code[i + 1] == ch && code[i + 2] == ch -> {
          val q = ch
          out.append(q).append(q).append(q)
          i += 3
          while (i < n) {
            if (code[i] == '\\' && i + 1 < n) {
              out.append(code[i]).append(code[i + 1])
              i += 2
              continue
            }
            if (code[i] == q && i + 2 < n && code[i + 1] == q && code[i + 2] == q) {
              out.append(q).append(q).append(q)
              i += 3
              break
            }
            out.append(code[i])
            i++
          }
        }
        ch == '"' || ch == '\'' -> {
          val q = ch
          out.append(q)
          i++
          while (i < n) {
            if (code[i] == '\\' && i + 1 < n) {
              out.append(code[i]).append(code[i + 1])
              i += 2
              continue
            }
            val c = code[i]
            out.append(c)
            i++
            if (c == q || c == '\n') break
          }
        }
        else -> {
          out.append(ch)
          i++
        }
      }
    }
    return out.toString()
  }
}

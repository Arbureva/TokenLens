const vscode = require('vscode');

// gpt-tokenizer 按词表分入口,各自带词表数据
const o200k = require('gpt-tokenizer/encoding/o200k_base');
const cl100k = require('gpt-tokenizer/encoding/cl100k_base');

const ENCODERS = {
  o200k_base: o200k,
  cl100k_base: cl100k,
};

let statusBarItem;
let debounceTimer;

function getConfig() {
  return vscode.workspace.getConfiguration('tokenlens');
}

function currentEncoding() {
  const enc = getConfig().get('encoding', 'o200k_base');
  return ENCODERS[enc] ? enc : 'o200k_base';
}

function countTokens(text) {
  const enc = currentEncoding();
  return ENCODERS[enc].encode(text).length;
}

/**
 * 收集当前编辑器所有选区文本(支持多光标),返回 { text, charCount } 或 null
 */
function getSelectedText(editor) {
  if (!editor) return null;
  const selections = editor.selections.filter((s) => !s.isEmpty);
  if (selections.length === 0) return null;
  const parts = selections.map((s) => editor.document.getText(s));
  const text = parts.join('\n');
  return { text, charCount: [...text].length }; // 按 Unicode 码点数字符
}

function updateStatusBar() {
  const editor = vscode.window.activeTextEditor;
  const sel = getSelectedText(editor);

  if (!sel) {
    statusBarItem.hide();
    return;
  }

  const maxChars = getConfig().get('maxChars', 2000000);
  const encName = currentEncoding() === 'o200k_base' ? 'o200k' : 'cl100k';

  if (sel.text.length > maxChars) {
    statusBarItem.text = `$(symbol-number) Tokens: 选区过长`;
    statusBarItem.tooltip = `选区超过 ${maxChars.toLocaleString()} 字符,跳过精确计数。可在设置中调大 tokenlens.maxChars`;
    statusBarItem.show();
    return;
  }

  let tokens;
  try {
    tokens = countTokens(sel.text);
  } catch (e) {
    statusBarItem.text = `$(symbol-number) Tokens: 计数出错`;
    statusBarItem.tooltip = String(e);
    statusBarItem.show();
    return;
  }

  const ratio = sel.charCount > 0 ? (tokens / sel.charCount).toFixed(2) : '0';
  statusBarItem.text = `$(symbol-number) Tokens: ${tokens.toLocaleString()} (${encName})`;
  statusBarItem.tooltip = new vscode.MarkdownString(
    [
      `**选区 Token 统计**`,
      ``,
      `- Token 数:**${tokens.toLocaleString()}**`,
      `- 字符数(码点):${sel.charCount.toLocaleString()}`,
      `- Token/字符比:${ratio}`,
      `- 词表:\`${currentEncoding()}\``,
      ``,
      `点击切换词表。注意:不同模型分词器不同,此数值对非 OpenAI 模型仅为近似估算。`,
    ].join('\n')
  );
  statusBarItem.show();
}

function scheduleUpdate() {
  clearTimeout(debounceTimer);
  // 防抖 150ms:拖动选区时不至于每个事件都跑一次 BPE
  debounceTimer = setTimeout(updateStatusBar, 150);
}

async function switchEncoding() {
  const cfg = getConfig();
  const next = currentEncoding() === 'o200k_base' ? 'cl100k_base' : 'o200k_base';
  await cfg.update('encoding', next, vscode.ConfigurationTarget.Global);
  updateStatusBar();
  vscode.window.setStatusBarMessage(`TokenLens: 已切换到 ${next}`, 2000);
}

function countWholeFile() {
  const editor = vscode.window.activeTextEditor;
  if (!editor) {
    vscode.window.showInformationMessage('没有打开的编辑器。');
    return;
  }
  const text = editor.document.getText();
  const maxChars = getConfig().get('maxChars', 2000000);
  if (text.length > maxChars) {
    vscode.window.showWarningMessage(`文件超过 ${maxChars.toLocaleString()} 字符,跳过计数。`);
    return;
  }
  const tokens = countTokens(text);
  vscode.window.showInformationMessage(
    `整个文件:${tokens.toLocaleString()} tokens(${currentEncoding()},${[...text].length.toLocaleString()} 字符)`
  );
}

function activate(context) {
  statusBarItem = vscode.window.createStatusBarItem(vscode.StatusBarAlignment.Right, 100);
  statusBarItem.command = 'tokenlens.switchEncoding';
  context.subscriptions.push(statusBarItem);

  context.subscriptions.push(
    vscode.window.onDidChangeTextEditorSelection(scheduleUpdate),
    vscode.window.onDidChangeActiveTextEditor(scheduleUpdate),
    vscode.workspace.onDidChangeConfiguration((e) => {
      if (e.affectsConfiguration('tokenlens')) updateStatusBar();
    }),
    vscode.commands.registerCommand('tokenlens.switchEncoding', switchEncoding),
    vscode.commands.registerCommand('tokenlens.countWholeFile', countWholeFile)
  );

  updateStatusBar();
}

function deactivate() {
  clearTimeout(debounceTimer);
}

module.exports = { activate, deactivate };

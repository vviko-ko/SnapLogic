// State Store
let programBlocks = [];
let variables = {};
let isRunning = false;
let blockIdCounter = 1;

// DOM Elements
const canvasDropzone = document.getElementById('canvasDropzone');
const emptyState = document.getElementById('emptyState');
const blockCountBadge = document.getElementById('blockCountBadge');
const pythonCodeOutput = document.getElementById('pythonCodeOutput');
const variableTableBody = document.getElementById('variableTableBody');
const consoleOutput = document.getElementById('consoleOutput');
const presetSelect = document.getElementById('presetSelect');
const runBtn = document.getElementById('runBtn');
const stepBtn = document.getElementById('stepBtn');
const resetBtn = document.getElementById('resetBtn');
const copyCodeBtn = document.getElementById('copyCodeBtn');
const clearConsoleBtn = document.getElementById('clearConsoleBtn');
const trashZone = document.getElementById('trashZone');

// Event Listeners
document.addEventListener('DOMContentLoaded', () => {
  setupDragAndDrop();
  setupEventListeners();
  updateUI();
});

function setupEventListeners() {
  runBtn.addEventListener('click', runProgram);
  stepBtn.addEventListener('click', stepProgram);
  resetBtn.addEventListener('click', resetProgram);
  copyCodeBtn.addEventListener('click', copyCode);
  clearConsoleBtn.addEventListener('click', clearConsole);
  presetSelect.addEventListener('change', (e) => loadPreset(e.target.value));
}

// Drag and Drop
function setupDragAndDrop() {
  const paletteItems = document.querySelectorAll('.palette-item');
  paletteItems.forEach(item => {
    item.addEventListener('dragstart', (e) => {
      e.dataTransfer.setData('block-type', item.dataset.type);
    });
  });

  canvasDropzone.addEventListener('dragover', (e) => {
    e.preventDefault();
    canvasDropzone.classList.add('drag-over');
  });

  canvasDropzone.addEventListener('dragleave', () => {
    canvasDropzone.classList.remove('drag-over');
  });

  canvasDropzone.addEventListener('drop', (e) => {
    e.preventDefault();
    canvasDropzone.classList.remove('drag-over');
    const type = e.dataTransfer.getData('block-type');
    if (type) {
      addBlock(type);
    }
  });

  trashZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    trashZone.classList.add('drag-over');
  });

  trashZone.addEventListener('dragleave', () => {
    trashZone.classList.remove('drag-over');
  });

  trashZone.addEventListener('drop', (e) => {
    e.preventDefault();
    trashZone.classList.remove('drag-over');
    const blockId = e.dataTransfer.getData('block-id');
    if (blockId) {
      removeBlock(parseInt(blockId));
    }
  });
}

function addBlock(type, parentList = programBlocks, extraData = {}) {
  const newBlock = {
    id: blockIdCounter++,
    type: type,
    ...getInitialDataForType(type, extraData)
  };
  parentList.push(newBlock);
  updateUI();
  return newBlock;
}

function getInitialDataForType(type, extraData) {
  switch (type) {
    case 'variable':
      return { varName: extraData.varName || 'x', valueExpr: extraData.valueExpr || '5' };
    case 'print':
      return { expr: extraData.expr || 'x' };
    case 'loop':
      return { varName: extraData.varName || 'i', start: extraData.start || 0, end: extraData.end || 3, body: extraData.body || [] };
    case 'ifelse':
      return { condition: extraData.condition || 'x > 3', thenBody: extraData.thenBody || [], elseBody: extraData.elseBody || [] };
    default:
      return {};
  }
}

function removeBlock(id, list = programBlocks) {
  const index = list.findIndex(b => b.id === id);
  if (index !== -1) {
    list.splice(index, 1);
    updateUI();
    return true;
  }
  for (let b of list) {
    if (b.body && removeBlock(id, b.body)) return true;
    if (b.thenBody && removeBlock(id, b.thenBody)) return true;
    if (b.elseBody && removeBlock(id, b.elseBody)) return true;
  }
  return false;
}

function updateUI() {
  renderBlocks();
  updateGeneratedCode();
  updateBlockCount();
}

function updateBlockCount() {
  const count = countTotalBlocks(programBlocks);
  blockCountBadge.textContent = `${count} Block${count === 1 ? '' : 's'}`;
  if (count === 0) {
    emptyState.style.display = 'flex';
  } else {
    emptyState.style.display = 'none';
  }
}

function countTotalBlocks(list) {
  let count = 0;
  for (let b of list) {
    count++;
    if (b.body) count += countTotalBlocks(b.body);
    if (b.thenBody) count += countTotalBlocks(b.thenBody);
    if (b.elseBody) count += countTotalBlocks(b.elseBody);
  }
  return count;
}

function renderBlocks() {
  canvasDropzone.innerHTML = '';
  if (programBlocks.length === 0) {
    canvasDropzone.appendChild(emptyState);
    return;
  }

  programBlocks.forEach(block => {
    const el = createBlockElement(block, programBlocks);
    canvasDropzone.appendChild(el);
  });
}

function createBlockElement(block, parentList) {
  const el = document.createElement('div');
  el.className = `rendered-block type-${block.type}`;
  el.dataset.id = block.id;
  el.draggable = true;

  el.addEventListener('dragstart', (e) => {
    e.dataTransfer.setData('block-id', block.id);
  });

  const row = document.createElement('div');
  row.className = 'block-row';

  switch (block.type) {
    case 'variable': {
      row.innerHTML = `
        <span class="block-tag">Set</span>
        <input type="text" class="input-sm" value="${block.varName}" onchange="updateBlockField(${block.id}, 'varName', this.value)">
        <span>=</span>
        <input type="text" class="input-md" value="${block.valueExpr}" onchange="updateBlockField(${block.id}, 'valueExpr', this.value)">
      `;
      break;
    }
    case 'print': {
      row.innerHTML = `
        <span class="block-tag">Print</span>
        <span>(</span>
        <input type="text" class="input-md" value="${block.expr}" onchange="updateBlockField(${block.id}, 'expr', this.value)">
        <span>)</span>
      `;
      break;
    }
    case 'loop': {
      row.innerHTML = `
        <span class="block-tag">For</span>
        <input type="text" class="input-sm" value="${block.varName}" onchange="updateBlockField(${block.id}, 'varName', this.value)">
        <span>in range(</span>
        <input type="number" class="input-sm" value="${block.start}" onchange="updateBlockField(${block.id}, 'start', parseInt(this.value))">
        <span>,</span>
        <input type="number" class="input-sm" value="${block.end}" onchange="updateBlockField(${block.id}, 'end', parseInt(this.value))">
        <span>)</span>
      `;
      break;
    }
    case 'ifelse': {
      row.innerHTML = `
        <span class="block-tag">If</span>
        <input type="text" class="input-md" value="${block.condition}" onchange="updateBlockField(${block.id}, 'condition', this.value)">
      `;
      break;
    }
  }

  const deleteBtn = document.createElement('button');
  deleteBtn.className = 'remove-block-btn';
  deleteBtn.innerHTML = '✕';
  deleteBtn.onclick = () => removeBlock(block.id, parentList);
  row.appendChild(deleteBtn);

  el.appendChild(row);

  if (block.type === 'loop') {
    const label = document.createElement('div');
    label.className = 'nested-label';
    label.textContent = 'Do:';
    el.appendChild(label);

    const bodyContainer = document.createElement('div');
    bodyContainer.className = 'nested-container';
    block.body.forEach(nestedB => {
      bodyContainer.appendChild(createBlockElement(nestedB, block.body));
    });

    const addNestedBtn = document.createElement('button');
    addNestedBtn.className = 'btn-sm';
    addNestedBtn.textContent = '+ Add Block to Loop';
    addNestedBtn.onclick = () => {
      addBlock('print', block.body, { expr: block.varName });
    };
    bodyContainer.appendChild(addNestedBtn);
    el.appendChild(bodyContainer);
  }

  if (block.type === 'ifelse') {
    const thenLabel = document.createElement('div');
    thenLabel.className = 'nested-label';
    thenLabel.textContent = 'Then:';
    el.appendChild(thenLabel);

    const thenContainer = document.createElement('div');
    thenContainer.className = 'nested-container';
    block.thenBody.forEach(nestedB => {
      thenContainer.appendChild(createBlockElement(nestedB, block.thenBody));
    });

    const addThenBtn = document.createElement('button');
    addThenBtn.className = 'btn-sm';
    addThenBtn.textContent = '+ Add to Then Branch';
    addThenBtn.onclick = () => addBlock('print', block.thenBody, { expr: '"True"' });
    thenContainer.appendChild(addThenBtn);
    el.appendChild(thenContainer);

    const elseLabel = document.createElement('div');
    elseLabel.className = 'nested-label';
    elseLabel.textContent = 'Else:';
    el.appendChild(elseLabel);

    const elseContainer = document.createElement('div');
    elseContainer.className = 'nested-container';
    block.elseBody.forEach(nestedB => {
      elseContainer.appendChild(createBlockElement(nestedB, block.elseBody));
    });

    const addElseBtn = document.createElement('button');
    addElseBtn.className = 'btn-sm';
    addElseBtn.textContent = '+ Add to Else Branch';
    addElseBtn.onclick = () => addBlock('print', block.elseBody, { expr: '"False"' });
    elseContainer.appendChild(addElseBtn);
    el.appendChild(elseContainer);
  }

  return el;
}

window.updateBlockField = function(id, field, value) {
  const block = findBlockById(id, programBlocks);
  if (block) {
    block[field] = value;
    updateGeneratedCode();
  }
};

function findBlockById(id, list) {
  for (let b of list) {
    if (b.id === id) return b;
    if (b.body) {
      const found = findBlockById(id, b.body);
      if (found) return found;
    }
    if (b.thenBody) {
      const found = findBlockById(id, b.thenBody);
      if (found) return found;
    }
    if (b.elseBody) {
      const found = findBlockById(id, b.elseBody);
      if (found) return found;
    }
  }
  return null;
}

// Code Exporter
function updateGeneratedCode() {
  if (programBlocks.length === 0) {
    pythonCodeOutput.textContent = '# Drag blocks into workspace to generate Python code...';
    return;
  }
  let code = generatePythonCode(programBlocks, 0);
  pythonCodeOutput.textContent = code;
}

function generatePythonCode(blocks, indent = 0) {
  let lines = [];
  const pad = '    '.repeat(indent);
  blocks.forEach(b => {
    switch (b.type) {
      case 'variable':
        lines.push(`${pad}${b.varName} = ${b.valueExpr}`);
        break;
      case 'print':
        lines.push(`${pad}print(${b.expr})`);
        break;
      case 'loop':
        lines.push(`${pad}for ${b.varName} in range(${b.start}, ${b.end}):`);
        if (b.body.length === 0) {
          lines.push(`${pad}    pass`);
        } else {
          lines.push(generatePythonCode(b.body, indent + 1));
        }
        break;
      case 'ifelse':
        lines.push(`${pad}if ${b.condition}:`);
        if (b.thenBody.length === 0) {
          lines.push(`${pad}    pass`);
        } else {
          lines.push(generatePythonCode(b.thenBody, indent + 1));
        }
        lines.push(`${pad}else:`);
        if (b.elseBody.length === 0) {
          lines.push(`${pad}    pass`);
        } else {
          lines.push(generatePythonCode(b.elseBody, indent + 1));
        }
        break;
    }
  });
  return lines.join('\n');
}

// Execution Engine
async function runProgram() {
  if (isRunning) return;
  isRunning = true;
  runBtn.disabled = true;
  variables = {};
  updateVariableTable();
  logConsole('system', 'Starting program execution...');

  try {
    await executeBlockList(programBlocks);
    logConsole('system', '--- Program finished ---');
  } catch (err) {
    logConsole('error', `Error: ${err.message}`);
  } finally {
    isRunning = false;
    runBtn.disabled = false;
    clearExecutionHighlights();
  }
}

async function executeBlockList(blocks) {
  for (let b of blocks) {
    highlightBlock(b.id);
    await delay(300);

    switch (b.type) {
      case 'variable': {
        const val = evaluateExpression(b.valueExpr, variables);
        variables[b.varName] = val;
        updateVariableTable();
        break;
      }
      case 'print': {
        const val = evaluateExpression(b.expr, variables);
        logConsole('output', String(val));
        break;
      }
      case 'loop': {
        for (let i = b.start; i < b.end; i++) {
          variables[b.varName] = i;
          updateVariableTable();
          await executeBlockList(b.body);
        }
        break;
      }
      case 'ifelse': {
        const cond = evaluateCondition(b.condition, variables);
        if (cond) {
          await executeBlockList(b.thenBody);
        } else {
          await executeBlockList(b.elseBody);
        }
        break;
      }
    }
  }
}

function evaluateExpression(expr, scope) {
  expr = expr.trim();
  if (!isNaN(expr)) return parseFloat(expr);
  if ((expr.startsWith('"') && expr.endsWith('"')) || (expr.startsWith("'") && expr.endsWith("'"))) {
    return expr.slice(1, -1);
  }
  if (expr in scope) return scope[expr];
  
  // Try evaluating variable arithmetic e.g. "total + i" or "x > 5"
  try {
    const keys = Object.keys(scope);
    const vals = Object.values(scope);
    const fn = new Function(...keys, `return ${expr};`);
    return fn(...vals);
  } catch (e) {
    if (expr in scope) return scope[expr];
    return expr;
  }
}

function evaluateCondition(cond, scope) {
  try {
    const keys = Object.keys(scope);
    const vals = Object.values(scope);
    const fn = new Function(...keys, `return Boolean(${cond});`);
    return fn(...vals);
  } catch (e) {
    return false;
  }
}

function highlightBlock(id) {
  clearExecutionHighlights();
  const el = document.querySelector(`.rendered-block[data-id="${id}"]`);
  if (el) el.classList.add('executing');
}

function clearExecutionHighlights() {
  document.querySelectorAll('.rendered-block').forEach(el => el.classList.remove('executing'));
}

function updateVariableTable() {
  const keys = Object.keys(variables);
  if (keys.length === 0) {
    variableTableBody.innerHTML = `<tr><td colspan="3" class="empty-table">No variables initialized</td></tr>`;
    return;
  }
  variableTableBody.innerHTML = keys.map(k => `
    <tr>
      <td>${k}</td>
      <td>${variables[k]}</td>
      <td>${typeof variables[k]}</td>
    </tr>
  `).join('');
}

function logConsole(type, text) {
  const div = document.createElement('div');
  div.className = `console-line ${type}-line`;
  div.textContent = text;
  consoleOutput.appendChild(div);
  consoleOutput.scrollTop = consoleOutput.scrollHeight;
}

function clearConsole() {
  consoleOutput.innerHTML = '<div class="console-line system-line">> Console cleared.</div>';
}

function resetProgram() {
  variables = {};
  updateVariableTable();
  clearConsole();
  clearExecutionHighlights();
}

function stepProgram() {
  runProgram();
}

function copyCode() {
  const code = pythonCodeOutput.textContent;
  navigator.clipboard.writeText(code);
  alert('Generated Python code copied to clipboard!');
}

function loadPreset(presetKey) {
  programBlocks = [];
  blockIdCounter = 1;
  switch (presetKey) {
    case 'basic':
      addBlock('variable', programBlocks, { varName: 'x', valueExpr: '10' });
      addBlock('print', programBlocks, { expr: 'x' });
      break;
    case 'loop':
      addBlock('loop', programBlocks, { varName: 'i', start: 0, end: 4, body: [] });
      programBlocks[0].body.push({ id: blockIdCounter++, type: 'print', expr: 'i' });
      break;
    case 'ifelse':
      addBlock('variable', programBlocks, { varName: 'x', valueExpr: '7' });
      addBlock('ifelse', programBlocks, { condition: 'x > 5' });
      programBlocks[1].thenBody.push({ id: blockIdCounter++, type: 'print', expr: '"x is greater than 5"' });
      programBlocks[1].elseBody.push({ id: blockIdCounter++, type: 'print', expr: '"x is 5 or smaller"' });
      break;
    case 'accumulator':
      addBlock('variable', programBlocks, { varName: 'total', valueExpr: '0' });
      addBlock('loop', programBlocks, { varName: 'n', start: 1, end: 6 });
      programBlocks[1].body.push({ id: blockIdCounter++, type: 'variable', varName: 'total', valueExpr: 'total + n' });
      addBlock('print', programBlocks, { expr: 'total' });
      break;
  }
  updateUI();
}

function delay(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

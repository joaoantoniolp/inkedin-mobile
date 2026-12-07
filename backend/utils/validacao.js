// Funções simples de validação de entrada, usadas pelas rotas

export const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

export const UFS = [
  'AC','AL','AP','AM','BA','CE','DF','ES','GO','MA','MT','MS','MG','PA',
  'PB','PR','PE','PI','RJ','RN','RS','RO','RR','SC','SP','SE','TO',
];

// Converte para inteiro positivo; devolve null se não for um id válido
export const idValido = (valor) => {
  const n = Number(valor);
  return Number.isInteger(n) && n > 0 ? n : null;
};

// Texto opcional: corta espaços e limita o tamanho. undefined/null viram null.
export const textoOpcional = (valor, max) => {
  if (valor === undefined || valor === null) return null;
  const texto = String(valor).trim();
  return texto ? texto.slice(0, max) : null;
};

// Número opcional >= 0; devolve NaN se vier algo que não é número
export const numeroOpcional = (valor) => {
  if (valor === undefined || valor === null || valor === '') return 0;
  const n = Number(valor);
  return Number.isFinite(n) && n >= 0 ? n : NaN;
};

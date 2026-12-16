/** Corpo JSON de todo erro da API (ErroResposta do back). */
export interface ErroResposta {
  status: number;
  mensagem: string;
  erros: string[];
}

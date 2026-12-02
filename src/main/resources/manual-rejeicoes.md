Rejeicao 204 - Duplicidade de NF-e.
A SEFAZ ja possui uma NF-e autorizada com a mesma chave de acesso.
Causa comum: o sistema reenviou uma nota que ja tinha sido autorizada, normalmente apos um timeout na primeira tentativa.
Procedimento do time: NAO gerar nova numeracao. Consultar a situacao da chave na SEFAZ (consulta protocolo), recuperar o protocolo de autorizacao e atualizar o status da nota para Autorizada.
---
Rejeicao 539 - Duplicidade de NF-e com diferenca na chave de acesso.
Ja existe uma NF-e com o mesmo CNPJ, modelo, serie e numero, mas com chave de acesso diferente.
Causa comum: a nota foi reenviada com algum campo alterado que compoe a chave, como o codigo numerico (cNF) ou a data de emissao.
Procedimento do time: verificar qual das duas chaves esta autorizada. Se a nota original estiver autorizada, cancelar o registro duplicado internamente. Se nenhuma estiver correta, inutilizar o numero. Casos sem solucao clara vao para a fila FISCAL-N2 com o print das duas chaves.
---
Rejeicao 225 - Falha no schema XML da NF-e.
O XML enviado nao respeita o schema (XSD) oficial da versao do layout.
Causa comum: campo obrigatorio ausente, tamanho de campo excedido, caractere invalido ou tag fora da ordem.
Procedimento do time: validar o XML localmente contra o XSD da versao vigente antes do reenvio. O log do servico de transmissao mostra a tag que falhou. Nunca editar o XML manualmente em producao.
---
Rejeicao 228 - Data de emissao muito atrasada.
A data de emissao informada e anterior ao limite aceito pela SEFAZ para transmissao.
Causa comum: nota gerada e esquecida em fila, ou contingencia que nao foi transmitida a tempo.
Procedimento do time: emitir nova NF-e com data atual e inutilizar a numeracao da nota antiga. Registrar o ocorrido no chamado de origem.
---
Rejeicao 233 - IE do destinatario nao cadastrada.
A inscricao estadual informada para o destinatario nao existe no cadastro da SEFAZ da UF dele.
Causa comum: IE digitada errada no cadastro do cliente, ou cliente que passou a ser nao contribuinte.
Procedimento do time: conferir a IE no Sintegra ou no cadastro centralizado de contribuintes. Corrigir o cadastro do cliente e reenviar. Se o cliente nao for contribuinte, ajustar o indicador de IE do destinatario.
---
Rejeicao 301 - Uso denegado: irregularidade fiscal do emitente.
A SEFAZ bloqueou o uso porque o emitente esta com situacao cadastral irregular.
Causa comum: inscricao estadual do emitente suspensa ou cancelada.
Procedimento do time: a nota denegada nao pode ser cancelada nem reutilizada, o numero fica consumido. Avisar o cliente para regularizar a situacao junto a SEFAZ. Nao e problema tecnico do sistema, nao abrir bug.
---
Rejeicao 302 - Uso denegado: irregularidade fiscal do destinatario.
A SEFAZ bloqueou o uso porque o destinatario esta com situacao cadastral irregular.
Causa comum: inscricao estadual do destinatario suspensa ou baixada.
Procedimento do time: o numero fica consumido. Orientar o cliente a verificar o cadastro do destinatario antes de emitir novamente. Nao abrir bug.
---
Rejeicao 778 - Informado NCM inexistente.
O codigo NCM de algum item nao existe na tabela vigente.
Causa comum: tabela de NCM desatualizada no cadastro de produtos apos alteracao da TIPI.
Procedimento do time: identificar o item pelo numero (nItem) no retorno, corrigir o NCM no cadastro do produto e reenviar. Se varios clientes tiverem o mesmo erro no mesmo dia, avisar o time de cadastros para revisar a carga da tabela.
---
Politica geral de reenvio do time.
Antes de reenviar qualquer nota rejeitada, sempre consultar a situacao da chave na SEFAZ, para evitar duplicidade.
Reenvios automaticos tem limite de 3 tentativas com intervalo crescente. Depois disso a nota vai para a fila de analise manual.
Duvidas fora deste manual: canal interno #suporte-fiscal.

#!/usr/bin/env bash
# Percorre o fluxo completo pela API. Precisa de um banco sem dados, porque os registros criados ficam nele.
# Uso: TRIAGEM_USUARIO=rh TRIAGEM_SENHA=... ./scripts/teste-fluxo.sh http://localhost:8080
set -euo pipefail

URL="${1:-http://localhost:8080}"
LOGIN="${TRIAGEM_USUARIO:-rh}:${TRIAGEM_SENHA:?defina TRIAGEM_SENHA}"
CORPO=""

# pedir <status esperado> <método> <rota> [json]
pedir() {
  local resposta status
  resposta=$(curl -s -u "$LOGIN" -w '\n%{http_code}' -X "$2" "$URL$3" \
    -H 'Content-Type: application/json' ${4:+-d "$4"})
  status="${resposta##*$'\n'}"
  CORPO="${resposta%$'\n'*}"
  if [ "$status" != "$1" ]; then
    echo "FALHOU $2 $3: esperado $1, veio $status: $CORPO"
    exit 1
  fi
  echo "ok $status $2 $3"
}

conferir() {
  if [[ "$CORPO" != *"$1"* ]]; then
    echo "FALHOU: esperava encontrar $1 em $CORPO"
    exit 1
  fi
}

id() { sed -E 's/^\{"id":([0-9]+).*/\1/' <<<"$CORPO"; }

for tentativa in $(seq 1 60); do
  if curl -fs "$URL/actuator/health" >/dev/null; then break; fi
  if [ "$tentativa" = 60 ]; then echo "FALHOU: a API não respondeu"; exit 1; fi
  sleep 1
done

sem_login=$(curl -s -o /dev/null -w '%{http_code}' "$URL/api/vagas")
[ "$sem_login" = 401 ] || { echo "FALHOU: sem login veio $sem_login"; exit 1; }
echo "ok 401 sem login"

VAGA='{"codigo":"FLUXO-1","titulo":"Dev Java","descricao":"APIs","area":"Tecnologia","nivel":"PLENO","salario":5000,"experienciaMinima":4,"escolaridadeMinima":"SUPERIOR"}'
pedir 201 POST /api/vagas "$VAGA"; vaga=$(id)
pedir 409 POST /api/vagas "$VAGA"
pedir 400 POST /api/vagas '{}'

candidato() {
  echo "{\"nome\":\"$1\",\"email\":\"$2\",\"cpf\":\"$3\",\"telefone\":\"(55) 90000-0000\",\"dataNascimento\":\"1995-05-20\",\"escolaridade\":\"SUPERIOR\",\"anosExperiencia\":$4,\"pretensaoSalarial\":5000,\"resumo\":\"Java\"}"
}
pedir 201 POST /api/candidatos "$(candidato 'Pessoa Um' um@example.com 52998224725 1)"; um=$(id)
conferir '529.982.247-25'
pedir 201 POST /api/candidatos "$(candidato 'Pessoa Dois' dois@example.com 11144477735 4)"; dois=$(id)
pedir 409 POST /api/candidatos "$(candidato 'Pessoa Tres' tres@example.com 529.982.247-25 1)"

pedir 201 POST /api/candidaturas "{\"candidatoId\":$um,\"vagaId\":$vaga}"
pedir 201 POST /api/candidaturas "{\"candidatoId\":$dois,\"vagaId\":$vaga}"; candidatura=$(id)
pedir 409 POST /api/candidaturas "{\"candidatoId\":$dois,\"vagaId\":$vaga}"
pedir 409 DELETE "/api/vagas/$vaga"

pedir 200 POST "/api/vagas/$vaga/triagem"
pedir 200 GET "/api/vagas/$vaga/ranking"
[[ "$CORPO" == *'"pontuacao":100'*'"pontuacao":70'* ]] || { echo "FALHOU: ranking fora de ordem: $CORPO"; exit 1; }

pedir 409 PATCH "/api/candidaturas/$candidatura/etapa" '{"etapa":"APROVADA"}'
pedir 200 PATCH "/api/candidaturas/$candidatura/etapa" '{"etapa":"ENTREVISTA"}'
pedir 200 PATCH "/api/candidaturas/$candidatura/etapa" '{"etapa":"APROVADA"}'
pedir 409 POST "/api/candidaturas/$candidatura/triagem"
pedir 200 GET "/api/candidaturas?vagaId=$vaga&etapa=APROVADA"
conferir '"totalItens":1'

pedir 200 PATCH "/api/vagas/$vaga/encerrar"
conferir '"aberta":false'
echo "Fluxo completo OK"

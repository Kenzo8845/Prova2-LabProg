import AsyncStorage from '@react-native-async-storage/async-storage';
import { useCallback, useEffect, useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, TextInput, RefreshControl} from 'react-native';

const API_URL = 'http://192.168.1.11:8080';
const CHAVE = 'pedidosIds';

type Produto = { id: number; nome: string; descricao: string; preco: number; estoque: number };
type Pedido = { id: number; data: string; produto: Produto; quantidade: number };

async function mensagemDeErro(resposta: Response) {
    try {
        const corpo = await resposta.json();
        let texto: string = corpo.erro;
        const campos = corpo.campos ? Object.entries(corpo.campos).map(([c, m]) => `${c}: ${m}`) : [];
        if (campos.length > 0) {
            texto += '\n' + campos.join('\n');
        }
        return texto;
    } catch {
        return `Erro ${resposta.status}`;
    }
}

function requisicao(url: string, opcoes?: RequestInit) {
    const controle = new AbortController();
    const timer = setTimeout(() => controle.abort(), 5000);
    return fetch(url, { ...opcoes, signal: controle.signal }).finally(() => clearTimeout(timer));
}

async function lerIds(): Promise<number[]> {
    const texto = await AsyncStorage.getItem(CHAVE);
    return texto ? JSON.parse(texto) : [];
}

async function salvarIds(ids: number[]) {
    await AsyncStorage.setItem(CHAVE, JSON.stringify(ids));
}

function formatarData(data: string) {
    const [dia, hora] = data.split('T');
    const [ano, mes, d] = dia.split('-');
    return `${d}/${mes}/${ano} ${hora.slice(0, 5)}`;
}

export default function Index() {
    const [produtos, setProdutos] = useState<Produto[]>([]);
    const [pedidos, setPedidos] = useState<Pedido[]>([]);
    const [produtoId, setProdutoId] = useState<number | null>(null);
    const [quantidade, setQuantidade] = useState('');
    const [erro, setErro] = useState('');
    const [sucesso, setSucesso] = useState('');
    const [atualizando, setAtualizando] = useState(false);

    const carregarProdutos = useCallback(async () => {
        try {
            const resposta = await requisicao(`${API_URL}/produtos`);
            if (!resposta.ok) {
                setErro(await mensagemDeErro(resposta));
                return;
            }
            setProdutos(await resposta.json());
        } catch {
            setErro('Não foi possível conectar à API');
        }
    }, []);

    const carregarPedidos = useCallback(async () => {
        try {
            const ids = await lerIds();
            const encontrados: Pedido[] = [];
            const validos: number[] = [];
            for (const id of ids) {
                const resposta = await requisicao(`${API_URL}/pedidos/${id}`);
                if (resposta.ok) {
                    encontrados.push(await resposta.json());
                    validos.push(id);
                } else if (resposta.status !== 404) {
                    setErro(await mensagemDeErro(resposta));
                    validos.push(id);
                }
            }
            await salvarIds(validos);
            setPedidos(encontrados);
        } catch {
            setErro('Não foi possível conectar à API');
        }
    }, []);

    const recarregar = useCallback(async () => {
        setErro('');
        await carregarProdutos();
        await carregarPedidos();
    }, [carregarProdutos, carregarPedidos]);

    useEffect(() => {
        recarregar();
    }, [recarregar]);

    async function puxarParaAtualizar() {
    setAtualizando(true);
    await recarregar();
    setAtualizando(false);
}

    async function criarPedido() {
        setErro('');
        setSucesso('');
        if (produtoId === null) {
            setErro('Escolha um produto');
            return;
        }
        try {
            const resposta = await requisicao(`${API_URL}/pedidos`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ produtoId, quantidade: Number(quantidade) }),
            });
            if (!resposta.ok) {
                setErro(await mensagemDeErro(resposta));
                await carregarProdutos();
                return;
            }
            const pedido: Pedido = await resposta.json();
            const ids = await lerIds();
            await salvarIds([...ids, pedido.id]);
            setSucesso('Pedido criado');
            setQuantidade('');
            await recarregar();
        } catch {
            setErro('Não foi possível conectar à API');
        }
    }

    async function cancelar(id: number) {
        setErro('');
        setSucesso('');
        try {
            const resposta = await requisicao(`${API_URL}/pedidos/${id}`, { method: 'DELETE' });
            if (!resposta.ok && resposta.status !== 404) {
                setErro(await mensagemDeErro(resposta));
                return;
            }
            const ids = await lerIds();
            await salvarIds(ids.filter((i) => i !== id));
            setSucesso('Pedido cancelado');
            await recarregar();
        } catch {
            setErro('Não foi possível conectar à API');
        }
    }

    return (
        <ScrollView 
        contentContainerStyle={estilos.tela} 
        refreshControl={<RefreshControl refreshing={atualizando} onRefresh={puxarParaAtualizar} />}>
            <Text style={estilos.titulo}>Novo pedido</Text>
            {erro !== '' && <Text style={estilos.erro}>{erro}</Text>}
            {sucesso !== '' && <Text style={estilos.sucesso}>{sucesso}</Text>}
            {produtos.length === 0 && erro === '' && <Text>Nenhum produto cadastrado</Text>}
            {produtos.map((p) => (
                <Pressable
                    key={p.id}
                    onPress={() => setProdutoId(p.id)}
                    style={[estilos.item, produtoId === p.id && estilos.selecionado]}
                >
                    <Text>{p.nome} - R$ {p.preco} - estoque: {p.estoque}</Text>
                    <Text>{p.descricao}</Text>
                </Pressable>
            ))}
            <TextInput
                style={estilos.campo}
                placeholder="Quantidade"
                keyboardType="numeric"
                value={quantidade}
                onChangeText={setQuantidade}
            />
            <Pressable style={estilos.botao} onPress={criarPedido}>
                <Text style={estilos.textoBotao}>Fazer pedido</Text>
            </Pressable>
            <Text style={estilos.titulo}>Meus pedidos</Text>
            {pedidos.map((p) => (
                <Pressable key={p.id} style={estilos.item}>
                    <Text>Pedido {p.id} - {formatarData(p.data)}</Text>
                    <Text>{p.produto.nome} x {p.quantidade}</Text>
                    <Pressable style={estilos.cancelar} onPress={() => cancelar(p.id)}>
                        <Text style={estilos.textoBotao}>Cancelar</Text>
                    </Pressable>
                </Pressable>
            ))}
        </ScrollView>
    );
}

const estilos = StyleSheet.create({
    tela: { padding: 16, paddingTop: 48, gap: 8 },
    titulo: { fontSize: 20, fontWeight: 'bold', marginTop: 8 },
    erro: { color: 'red' },
    sucesso: { color: 'green' },
    item: { borderWidth: 1, borderColor: '#999', padding: 8, borderRadius: 4 },
    selecionado: { backgroundColor: '#cde' },
    campo: { borderWidth: 1, borderColor: '#999', padding: 8, borderRadius: 4 },
    botao: { backgroundColor: '#235', padding: 12, borderRadius: 4, alignItems: 'center' },
    cancelar: { backgroundColor: '#a22', padding: 8, borderRadius: 4, alignItems: 'center', marginTop: 4 },
    textoBotao: { color: 'white' },
});
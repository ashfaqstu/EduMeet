
#ifndef ADJACENCY_LIST_GRAPH_H
#define ADJACENCY_LIST_GRAPH_H
#include "linkedList.h"
#include "GraphADT.h"
#include "queue.h"

class AdjacencyListGraph : public GraphADT
{
private:
    linkedList *nodeList = nullptr;

    bool dfs(int v, node *curr) const
    {
        if (is_present(v, curr->edges)) return true;
        curr->visited = 1;
        node* neighbour = curr->edges->head;
        while (neighbour != nullptr) {
            if (neighbour->visited == 0) {
                if (dfs(v, get_node(neighbour->element, nodeList))) return true;
            }
            neighbour = neighbour->next;
        }
        curr->visited = 0; 
        return false;
    }

public:
    void AddNode(int v) override
    {
        if (nodeList == nullptr) {
            nodeList = new linkedList();
            init(nodeList);
            append(v, nodeList);
            return;
        }
        if (is_present(v, nodeList)) {
            std::cout << "Node " << v << " already exists.
";
            return;
        }
        append(v, nodeList);
        std::cout << "Node " << v << " added.
";
    }

    void AddEdge(int u, int v) override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty. Please add nodes first.
";
            return;
        }
        if (!is_present(u, nodeList) || !is_present(v, nodeList)) {
            std::cout << "One or both nodes do not exist.
";
            return;
        }
        node *temp = get_node(u, nodeList);
        if (temp->edges == nullptr) {
            temp->edges = new linkedList();
            init(temp->edges);
        }
        if (is_present(v, temp->edges)) {
            std::cout << "Edge (" << u << ", " << v << ") already exists.
";
            return;
        }
        append(v, temp->edges);
        std::cout << "Edge (" << u << ", " << v << ") added.
";
    }

    bool CheckEdge(int u, int v) const override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty.
";
            return false;
        }
        if (!is_present(u, nodeList) || !is_present(v, nodeList)) {
            std::cout << "One or both nodes do not exist.
";
            return false;
        }
        node *temp = get_node(u, nodeList);
        if (temp->edges == nullptr) {
            std::cout << "No edges exist for node " << u << ".
";
            return false;
        }
        return is_present(v, temp->edges);
    }

    void RemoveNode(int v) override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty.
";
            return;
        }
        if (!is_present(v, nodeList)) {
            std::cout << "Node " << v << " does not exist.
";
            return;
        }
        node *temp = get_node(v, nodeList);
        if (temp->edges != nullptr) {
            free_list(temp->edges);
        }
        delete_node(temp, nodeList);
    }

    void RemoveEdge(int u, int v) override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty.
";
            return;
        }
        if (!is_present(u, nodeList) || !is_present(v, nodeList)) {
            std::cout << "One or both nodes do not exist.
";
            return;
        }
        node *temp = get_node(u, nodeList);
        if (temp->edges == nullptr) {
            std::cout << "No edges exist for node " << u << ".
";
            return;
        }
        node *edgeNode = get_node(v, temp->edges);
        delete_node(edgeNode, temp->edges);
    }

    bool CheckPath(int u, int v) const override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty.
";
            return false;
        }
        if (!is_present(u, nodeList) || !is_present(v, nodeList)) {
            std::cout << "One or both nodes do not exist.
";
            return false;
        }
        return dfs(v, get_node(u, nodeList));
    }

    linkedList GetNeighbors(int u) const override
    {
        if (nodeList == nullptr) {
            std::cout << "Graph is empty.
";
            return linkedList();
        }
        if (!is_present(u, nodeList)) {
            std::cout << "Node " << u << " does not exist.
";
            return linkedList();
        }
        node *temp = get_node(u, nodeList);
        return *(temp->edges);  // Correctly returning the adjacency list of the node
    }
};

#endif // ADJACENCY_LIST_GRAPH_H

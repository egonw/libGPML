package org.pathvisio.libgpml.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.util.List;

import org.bridgedb.Xref;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for GPML2013aWriter class.
 */
class TestGPML2013aWriter {

	/**
	 * A required Xref without a data source is written, with its identifier.
	 */
	@Test
	void writeXrefWithoutDataSource() throws Exception {
		Element dataNode = new Element("DataNode");
		GPML2013aWriter.GPML2013aWRITER.writeXref(new Xref("1", null), dataNode, true);

		assertXref("", "1", dataNode);
	}

	/**
	 * Incomplete Xrefs are the same after reading and writing a GPML2013a file.
	 */
	@Test
	void writeFileWithIncompleteXrefs(@TempDir File folder) throws Exception {
		File file = new File(getClass().getResource("/incomplete-xrefs-v2013a.gpml").toURI());
		PathwayModel model = new PathwayModel();
		model.readFromXml(file, true);
		File written = new File(folder, "written.gpml");
		GPML2013aWriter.GPML2013aWRITER.writeToXml(model, written, true);

		Element pathway = new SAXBuilder().build(written).getRootElement();
		assertXref("Ensembl", "", pathway.getChild("DataNode", pathway.getNamespace()));
		assertXref("", "1", pathway.getChild("State", pathway.getNamespace()));
		assertXref("", "1", pathway.getChild("Interaction", pathway.getNamespace()));
	}

	/**
	 * Shapes of cellular components are the same after reading and writing a GPML2013a file.
	 */
	@Test
	void writeFileWithCellularComponentShapes(@TempDir File folder) throws Exception {
		File file = new File(getClass().getResource("/cellular-component-shapes-v2013a.gpml").toURI());
		PathwayModel model = new PathwayModel();
		model.readFromXml(file, true);
		File written = new File(folder, "written.gpml");
		GPML2013aWriter.GPML2013aWRITER.writeToXml(model, written, true);

		Element pathway = new SAXBuilder().build(written).getRootElement();
		List<Element> shapes = pathway.getChildren("Shape", pathway.getNamespace());
		assertCell("Oval", shapes.get(0));
		assertCell("RoundedRectangle", shapes.get(1));
	}

	private void assertCell(String shapeType, Element shape) {
		assertEquals(shapeType, shape.getChild("Graphics", shape.getNamespace()).getAttributeValue("ShapeType"));
		List<Element> attributes = shape.getChildren("Attribute", shape.getNamespace());
		assertEquals(1, attributes.size());
		assertEquals("Cell", attributes.get(0).getAttributeValue("Value"));
	}

	private void assertXref(String database, String id, Element element) {
		Element xref = element.getChild("Xref", element.getNamespace());
		assertEquals(database, xref.getAttributeValue("Database"));
		assertEquals(id, xref.getAttributeValue("ID"));
	}

}

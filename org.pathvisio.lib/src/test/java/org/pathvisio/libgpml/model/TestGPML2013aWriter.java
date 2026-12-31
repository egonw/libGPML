package org.pathvisio.libgpml.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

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
		assertXref("", "1", pathway.getChild("Interaction", pathway.getNamespace()));
	}

	private void assertXref(String database, String id, Element element) {
		Element xref = element.getChild("Xref", element.getNamespace());
		assertEquals(database, xref.getAttributeValue("Database"));
		assertEquals(id, xref.getAttributeValue("ID"));
	}

}
